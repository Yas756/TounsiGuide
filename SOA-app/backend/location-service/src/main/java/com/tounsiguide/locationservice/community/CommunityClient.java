package com.tounsiguide.locationservice.community;

import com.tounsiguide.locationservice.common.security.ForbiddenException;
import jakarta.persistence.EntityNotFoundException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tounsiguide.locationservice.community.feign.CommunityFeignClient;
import feign.FeignException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Reads posts and comments from the Community Service (8081). {@code Post.locationId} stays the author's claim and is
 * only read (association-api.md, section 7). The one write is {@link #createPrecisionRequest}: the post author's
 * question about a suggested place, published as a reply in the discussion (Note 1).
 *
 * <p>Phase 6 – delegates to {@link CommunityFeignClient} (OpenFeign).</p>
 */
@Component
public class CommunityClient {

    /** Size of the pages read by {@link #findAllPosts()} (the Community Service's maximum). */
    static final int PAGE_SIZE = 50;
    /** Safety stop for {@link #findAllPosts()}: 50 x 2,000 = 100,000 posts. */
    static final int MAX_PAGES = 2_000;

    private final CommunityFeignClient feignClient;

    public CommunityClient(CommunityFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    /**
     * @return the post, or empty when the Community Service answers 404 (the post was deleted)
     * @throws CommunityServiceUnavailableException when it cannot be reached or fails
     */
    public Optional<PostSnapshot> findPost(long postId) {
        try {
            return Optional.ofNullable(feignClient.findPost(postId));
        } catch (CommunityServiceUnavailableException e) {
            throw e;
        } catch (Exception exception) {
            throw new CommunityServiceUnavailableException(exception);
        }
    }

    /** Comments of a post, oldest first; empty when the post does not exist. */
    public List<CommentSnapshot> findComments(long postId) {
        try {
            List<CommentSnapshot> comments = feignClient.findComments(postId);
            return Objects.requireNonNullElse(comments, List.of());
        } catch (CommunityServiceUnavailableException e) {
            throw e;
        } catch (Exception exception) {
            throw new CommunityServiceUnavailableException(exception);
        }
    }

    /**
     * Every published post (used once by the startup migration). {@code GET /api/v1/posts} is paged since
     * 2026-11-15, so the pages are read one after the other, newest first.
     */
    public List<PostSnapshot> findAllPosts() {
        List<PostSnapshot> posts = new ArrayList<>();
        try {
            for (int page = 0; page < MAX_PAGES; page++) {
                PostPage result = feignClient.findPosts(page, PAGE_SIZE);
                if (result == null || result.content() == null) {
                    break;
                }
                posts.addAll(result.content());
                if (result.content().isEmpty() || page + 1 >= result.totalPages()) {
                    break;
                }
            }
        } catch (CommunityServiceUnavailableException e) {
            throw e;
        } catch (Exception exception) {
            throw new CommunityServiceUnavailableException(exception);
        }
        return posts;
    }

    /**
     * Publishes the post author's precision request in the discussion (a reply under the suggestion comment) and lets
     * the Community Service notify the suggesters (Note 1). This is the only write this service makes there.
     *
     * @return the id of the new comment (null when the answer had no body)
     * @throws EntityNotFoundException when the post no longer exists (404)
     * @throws ForbiddenException when the Community Service refuses the author (403)
     * @throws CommunityServiceUnavailableException when it cannot be reached or fails
     */
    public Long createPrecisionRequest(long postId, PrecisionRequest request) {
        try {
            CommentSnapshot created = feignClient.createPrecisionRequest(postId, request);
            return created == null ? null : created.id();
        } catch (FeignException.NotFound exception) {
            throw new EntityNotFoundException("Post not found: " + postId);
        } catch (FeignException.Forbidden exception) {
            throw new ForbiddenException("Only the author of the post can ask for precision");
        } catch (CommunityServiceUnavailableException e) {
            throw e;
        } catch (Exception exception) {
            throw new CommunityServiceUnavailableException(exception);
        }
    }

    /** Body of {@code POST /internal/posts/{postId}/precision-requests} on the Community Service. */
    public record PrecisionRequest(
            String authorId,
            String authorName,
            Long parentCommentId,
            String content,
            List<String> suggesterIds,
            String locationName
    ) {
    }

    /** The Community Service's page of posts ({@code content, page, size, totalElements, totalPages}). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PostPage(List<PostSnapshot> content, int page, int size, long totalElements, int totalPages) {
    }

    /** The fields of the Community Service's PostResponse that this service uses. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PostSnapshot(
            Long id,
            String content,
            String authorId,
            String authorName,
            Long locationId,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    /** The fields of the Community Service's CommentResponse that this service uses. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CommentSnapshot(
            Long id,
            Long postId,
            String content,
            String authorId,
            String authorName,
            Instant createdAt
    ) {
    }
}
