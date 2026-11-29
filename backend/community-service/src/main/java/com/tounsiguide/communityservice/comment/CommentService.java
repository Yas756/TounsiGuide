package com.tounsiguide.communityservice.comment;

import com.tounsiguide.communityservice.common.error.InvalidParameterException;
import com.tounsiguide.communityservice.common.security.CurrentUser;
import com.tounsiguide.communityservice.common.security.ForbiddenException;
import com.tounsiguide.communityservice.location.PostChangeNotifier;
import com.tounsiguide.communityservice.media.MediaService;
import com.tounsiguide.communityservice.notification.NotificationService;
import com.tounsiguide.communityservice.notification.NotificationType;
import com.tounsiguide.communityservice.post.Post;
import com.tounsiguide.communityservice.post.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final PostChangeNotifier changeNotifier;
    private final MediaService mediaService;
    private final NotificationService notificationService;

    public CommentService(
            CommentRepository commentRepository,
            PostRepository postRepository,
            PostChangeNotifier changeNotifier,
            MediaService mediaService,
            NotificationService notificationService
    ) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.changeNotifier = changeNotifier;
        this.mediaService = mediaService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Comment createComment(Long postId, String content, CurrentUser user) {
        return createComment(postId, content, null, user);
    }

    /** @param mediaIds id from POST /api/v1/media (one at most; null or empty = none) */
    @Transactional
    public Comment createComment(Long postId, String content, List<String> mediaIds, CurrentUser user) {
        return createComment(postId, content, mediaIds, null, user);
    }

    /**
     * A comment, or a reply when {@code parentId} is set (the parent must be a visible comment of the same post).
     * A reply to a precision request is a PRECISION_RESPONSE and notifies the person who asked; any other reply
     * notifies the author of the parent comment. Nobody is notified of their own reply.
     */
    @Transactional
    public Comment createComment(Long postId, String content, List<String> mediaIds, Long parentId, CurrentUser user) {
        Post post = findPostOrThrow(postId);
        Comment parent = parentId == null ? null : findParentOrThrow(postId, parentId);
        Comment comment = new Comment(post, content, user.id(), user.displayName());
        if (parent != null) {
            comment.setParentId(parent.getId());
            comment.setKind(parent.getKind() == CommentKind.PRECISION_REQUEST
                    ? CommentKind.PRECISION_RESPONSE : CommentKind.COMMENT);
        }
        comment = commentRepository.save(comment);
        mediaService.attachToComment(comment.getId(), mediaIds, user);
        if (parent != null) {
            notifyReply(parent, comment, user, postId);
        }
        notifyPostAuthor(post, parent, comment, user);
        changeNotifier.postChanged(postId);
        return comment;
    }

    /**
     * The author of the post hears about every new comment on it, unless they wrote it or are already notified as the
     * author of the parent comment (a reply to their own comment).
     */
    private void notifyPostAuthor(Post post, Comment parent, Comment comment, CurrentUser user) {
        String postAuthor = post.getAuthorId();
        if (parent != null && postAuthor != null && postAuthor.equals(parent.getAuthorId())) {
            return;
        }
        notificationService.notify(postAuthor, user.id(), user.displayName(), NotificationType.POST_COMMENT,
                post.getId(), comment.getId(), user.displayName() + " a commenté votre publication.");
    }

    /**
     * The post author asks for more precision about a suggested place (called by the Location &amp; Matching Service
     * when the author uses "Demander une précision"). The request is saved as a PRECISION_REQUEST reply under the
     * suggestion comment ({@code parentCommentId}, when it is still a visible comment of the post; top-level
     * otherwise), and the suggesters (the parent comment's author and {@code suggesterIds}) are notified.
     *
     * @throws ForbiddenException when {@code authorId} is not the author of the post
     */
    @Transactional
    public Comment createPrecisionRequest(Long postId, String authorId, String authorName, Long parentCommentId,
                                          String content, Collection<String> suggesterIds, String locationName) {
        Post post = findPostOrThrow(postId);
        if (authorId == null || !authorId.equals(post.getAuthorId())) {
            throw new ForbiddenException("Only the author of the post can ask for precision");
        }
        Comment parent = null;
        if (parentCommentId != null) {
            parent = commentRepository.findById(parentCommentId)
                    .filter(c -> postId.equals(c.getPost().getId()) && !c.isRestricted())
                    .orElse(null);
        }
        Comment request = new Comment(post, content, authorId, authorName == null ? "Membre" : authorName);
        request.setKind(CommentKind.PRECISION_REQUEST);
        request.setParentId(parent == null ? null : parent.getId());
        request = commentRepository.save(request);

        Set<String> recipients = new LinkedHashSet<>();
        if (parent != null) {
            recipients.add(parent.getAuthorId());
        }
        if (suggesterIds != null) {
            suggesterIds.stream().filter(Objects::nonNull).forEach(recipients::add);
        }
        String place = locationName == null || locationName.isBlank() ? "le lieu que vous avez proposé" : "« " + locationName + " »";
        notificationService.notifyAll(recipients, authorId, request.getAuthorName(), NotificationType.PRECISION_REQUEST,
                postId, request.getId(), request.getAuthorName() + " vous demande une précision sur " + place + ".");
        changeNotifier.postChanged(postId);
        return request;
    }

    private void notifyReply(Comment parent, Comment reply, CurrentUser user, Long postId) {
        if (parent.getKind() == CommentKind.PRECISION_REQUEST) {
            notificationService.notify(parent.getAuthorId(), user.id(), user.displayName(),
                    NotificationType.PRECISION_RESPONSE, postId, reply.getId(),
                    user.displayName() + " a répondu à votre demande de précision.");
        } else {
            notificationService.notify(parent.getAuthorId(), user.id(), user.displayName(),
                    NotificationType.COMMENT_REPLY, postId, reply.getId(),
                    user.displayName() + " a répondu à votre commentaire.");
        }
    }

    @Transactional(readOnly = true)
    public List<Comment> getAllCommentsForPost(Long postId) {
        return getAllCommentsForPost(postId, false);
    }

    /** @param includeDeleted true for an administrator, who may still list the comments of a deleted post */
    @Transactional(readOnly = true)
    public List<Comment> getAllCommentsForPost(Long postId, boolean includeDeleted) {
        return getAllCommentsForPost(postId, includeDeleted, null);
    }

    /**
     * The comments a reader may see. An administrator sees everything. Others get 404 for a deleted post, and for a
     * restricted post unless they wrote it; restricted comments (S3-B07) are left out except the reader's own.
     */
    @Transactional(readOnly = true)
    public List<Comment> getAllCommentsForPost(Long postId, boolean admin, String viewerId) {
        Post post = findAnyPostOrThrow(postId);
        if (admin) {
            return commentRepository.findAllByPostIdOrderByCreatedAtAsc(postId);
        }
        if (post.isDeleted() || (post.isRestricted() && !post.getAuthorId().equals(viewerId))) {
            throw postNotFound(postId);
        }
        return commentRepository.findAllByPostIdOrderByCreatedAtAsc(postId).stream()
                .filter(comment -> !comment.isRestricted() || comment.getAuthorId().equals(viewerId))
                .toList();
    }

    @Transactional(readOnly = true)
    public Comment getCommentById(Long postId, Long commentId) {
        findPostOrThrow(postId);
        Comment comment = findCommentForPostOrThrow(postId, commentId);
        if (comment.isRestricted()) {
            throw new EntityNotFoundException("Comment not found: " + commentId);
        }
        return comment;
    }

    @Transactional
    public Comment updateComment(Long postId, Long commentId, String content, CurrentUser user) {
        return updateComment(postId, commentId, content, null, user);
    }

    /** @param mediaIds null keeps the current media; a list (even empty) replaces it */
    @Transactional
    public Comment updateComment(Long postId, Long commentId, String content, List<String> mediaIds, CurrentUser user) {
        findPostOrThrow(postId);
        Comment comment = findCommentForPostOrThrow(postId, commentId);
        user.requireAuthor(comment.getAuthorId());
        comment.setContent(content);
        Comment saved = commentRepository.save(comment);
        mediaService.replaceCommentMedia(commentId, mediaIds, user);
        changeNotifier.postChanged(postId);
        return saved;
    }

    /**
     * Unchanged by the soft delete: the author or an admin may still remove a comment of a deleted post.
     * Its replies (and theirs) are removed with it, deepest first, with their media.
     */
    @Transactional
    public void deleteComment(Long postId, Long commentId, CurrentUser user) {
        findAnyPostOrThrow(postId);
        Comment comment = findCommentForPostOrThrow(postId, commentId);
        user.requireAuthorOrAdmin(comment.getAuthorId());
        List<Comment> replies = descendantsOf(comment, commentRepository.findAllByPostIdOrderByCreatedAtAsc(postId));
        for (int i = replies.size() - 1; i >= 0; i--) {
            mediaService.deleteMediaOfComment(replies.get(i).getId());
            commentRepository.delete(replies.get(i));
        }
        if (!replies.isEmpty()) {
            commentRepository.flush();
        }
        mediaService.deleteMediaOfComment(comment.getId());
        commentRepository.delete(comment);
        changeNotifier.postChanged(postId);
    }

    /** Every reply under {@code root}, parents before their replies. */
    static List<Comment> descendantsOf(Comment root, List<Comment> postComments) {
        List<Comment> result = new ArrayList<>();
        if (root.getId() == null) {
            return result;
        }
        Set<Long> parents = new HashSet<>();
        parents.add(root.getId());
        boolean found = true;
        while (found) {
            found = false;
            for (Comment candidate : postComments) {
                Long id = candidate.getId();
                if (id != null && candidate.getParentId() != null && parents.contains(candidate.getParentId())
                        && !parents.contains(id)) {
                    result.add(candidate);
                    parents.add(id);
                    found = true;
                }
            }
        }
        return result;
    }

    /** The comment replied to: a visible comment of the same post, else 400 on {@code parentId}. */
    private Comment findParentOrThrow(Long postId, Long parentId) {
        return commentRepository.findById(parentId)
                .filter(parent -> postId.equals(parent.getPost().getId()) && !parent.isRestricted())
                .orElseThrow(() -> new InvalidParameterException("parentId",
                        "The comment you reply to does not exist in this post"));
    }

    /** A published post: the comments of a deleted or restricted post answer 404 (S2-B04, S3-B07). */
    private Post findPostOrThrow(Long postId) {
        Post post = findAnyPostOrThrow(postId);
        if (post.isDeleted() || post.isRestricted()) {
            throw postNotFound(postId);
        }
        return post;
    }

    private Post findAnyPostOrThrow(Long postId) {
        return postRepository.findById(postId).orElseThrow(() -> postNotFound(postId));
    }

    private static EntityNotFoundException postNotFound(Long postId) {
        return new EntityNotFoundException("Post not found: " + postId);
    }

    private Comment findCommentForPostOrThrow(Long postId, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Comment not found: " + commentId));

        if (!postId.equals(comment.getPost().getId())) {
            throw new EntityNotFoundException("Comment not found: " + commentId);
        }

        return comment;
    }
}
