package com.tounsiguide.businessservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tounsiguide.businessservice.client.feign.CommunityFeignClient;
import com.tounsiguide.businessservice.common.error.DependencyUnavailableException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Reads posts from the Community Service (8081), read only. The Business Service never changes a post and never
 * copies one into its own database: hiding a post from a wall is stored here as a separate override (S3-B05).
 *
 * <p>Phase 6 – delegates to {@link CommunityFeignClient} (OpenFeign).</p>
 */
@Component
public class CommunityClient {

    /** Ids per call to {@code GET /api/v1/posts/batch} (the Community Service's maximum). */
    static final int BATCH_SIZE = 50;

    private final CommunityFeignClient feignClient;

    public CommunityClient(CommunityFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    /**
     * The published posts among these ids (deleted ones are left out by the Community Service), in no
     * particular order.
     */
    public List<PostSnapshot> findPublishedPosts(Collection<Long> postIds) {
        List<Long> ids = postIds.stream().distinct().toList();
        List<PostSnapshot> posts = new ArrayList<>();
        try {
            for (int from = 0; from < ids.size(); from += BATCH_SIZE) {
                String chunk = ids.subList(from, Math.min(ids.size(), from + BATCH_SIZE)).stream()
                        .map(String::valueOf).collect(Collectors.joining(","));
                List<PostSnapshot> found = feignClient.findPostsBatch(chunk);
                if (found != null) {
                    posts.addAll(found);
                }
            }
        } catch (DependencyUnavailableException e) {
            throw e;
        } catch (Exception exception) {
            throw new DependencyUnavailableException("COMMUNITY_SERVICE_UNAVAILABLE",
                    "Le service des publications est temporairement indisponible", exception);
        }
        return posts;
    }

    /** The fields of the Community Service's PostResponse shown on a wall; media are passed on as they are. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PostSnapshot(
            Long id,
            String content,
            String authorId,
            String authorName,
            Long locationId,
            Instant createdAt,
            Instant updatedAt,
            List<Map<String, Object>> media
    ) {
    }
}
