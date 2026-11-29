package com.tounsiguide.communityservice.comment;

import com.tounsiguide.communityservice.comment.dto.CommentResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Service-to-service only (the Gateway routes no /internal path; the internal token is checked by
 * InternalTokenFilter). The Location &amp; Matching Service calls it when the post author asks for precision about a
 * suggested place: the request becomes a reply in the discussion and the suggesters are notified.
 */
@RestController
public class InternalPrecisionRequestController {

    private final CommentService commentService;
    private final CommentMapper commentMapper;

    public InternalPrecisionRequestController(CommentService commentService, CommentMapper commentMapper) {
        this.commentService = commentService;
        this.commentMapper = commentMapper;
    }

    @PostMapping("/internal/posts/{postId}/precision-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@PathVariable Long postId, @Valid @RequestBody PrecisionRequest request) {
        Comment comment = commentService.createPrecisionRequest(postId, request.authorId(), request.authorName(),
                request.parentCommentId(), request.content(), request.suggesterIds(), request.locationName());
        return commentMapper.toResponse(comment);
    }

    /**
     * @param authorId        the post author (checked against the post)
     * @param parentCommentId the comment the place was suggested in, if any
     * @param suggesterIds    members who suggested the place (notified with the parent comment's author)
     * @param locationName    shown in the notification
     */
    public record PrecisionRequest(
            @NotBlank String authorId,
            String authorName,
            @Positive Long parentCommentId,
            @NotBlank @Size(max = 1_000) String content,
            List<String> suggesterIds,
            String locationName
    ) {
    }
}
