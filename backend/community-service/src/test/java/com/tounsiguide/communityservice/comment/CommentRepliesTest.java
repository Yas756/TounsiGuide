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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Replies, precision requests on a suggested place, and the notifications they send (Note 1). */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CommentRepliesTest {

    private static final CurrentUser POST_AUTHOR = new CurrentUser("author-1", "Sarra", Set.of("MEMBER"));
    private static final CurrentUser SUGGESTER = new CurrentUser("member-2", "Ali", Set.of("MEMBER"));
    private static final CurrentUser OTHER = new CurrentUser("member-3", "Karim", Set.of("MEMBER"));

    @Mock
    private CommentRepository commentRepository;
    @Mock
    private PostRepository postRepository;
    @Mock
    private PostChangeNotifier changeNotifier;
    @Mock
    private MediaService mediaService;
    @Mock
    private NotificationService notificationService;

    private CommentService service;
    private Post post;
    private final AtomicLong ids = new AtomicLong(100);

    @BeforeEach
    void setUp() {
        service = new CommentService(commentRepository, postRepository, changeNotifier, mediaService, notificationService);
        post = mock(Post.class);
        when(post.getId()).thenReturn(1L);
        when(post.getAuthorId()).thenReturn("author-1");
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment saved = invocation.getArgument(0);
            if (saved.getId() == null) {
                ReflectionTestUtils.setField(saved, "id", ids.incrementAndGet());
            }
            return saved;
        });
    }

    private Comment existing(long id, String authorId, String authorName, CommentKind kind, Long parentId) {
        Comment comment = new Comment(post, "text " + id, authorId, authorName);
        ReflectionTestUtils.setField(comment, "id", id);
        comment.setKind(kind);
        comment.setParentId(parentId);
        when(commentRepository.findById(id)).thenReturn(Optional.of(comment));
        return comment;
    }

    @Test
    void aReplyIsLinkedToItsParentAndNotifiesTheParentAuthor() {
        existing(10L, "member-2", "Ali", CommentKind.COMMENT, null);

        Comment reply = service.createComment(1L, "Merci !", null, 10L, POST_AUTHOR);

        assertThat(reply.getParentId()).isEqualTo(10L);
        assertThat(reply.getKind()).isEqualTo(CommentKind.COMMENT);
        verify(notificationService).notify(eq("member-2"), eq("author-1"), eq("Sarra"), eq(NotificationType.COMMENT_REPLY),
                eq(1L), eq(reply.getId()), contains("a répondu à votre commentaire"));
    }

    @Test
    void aReplyToAPrecisionRequestIsAResponseAndNotifiesThePostAuthor() {
        existing(20L, "author-1", "Sarra", CommentKind.PRECISION_REQUEST, 10L);

        Comment answer = service.createComment(1L, "La succursale de la Marsa.", null, 20L, SUGGESTER);

        assertThat(answer.getKind()).isEqualTo(CommentKind.PRECISION_RESPONSE);
        assertThat(answer.getParentId()).isEqualTo(20L);
        verify(notificationService).notify(eq("author-1"), eq("member-2"), eq("Ali"),
                eq(NotificationType.PRECISION_RESPONSE), eq(1L), eq(answer.getId()), contains("demande de précision"));
    }

    @Test
    void aReplyMustTargetAVisibleCommentOfTheSamePost() {
        Post otherPost = mock(Post.class);
        when(otherPost.getId()).thenReturn(2L);
        Comment elsewhere = new Comment(otherPost, "Ailleurs", "member-2", "Ali");
        when(commentRepository.findById(30L)).thenReturn(Optional.of(elsewhere));
        Comment restricted = existing(31L, "member-2", "Ali", CommentKind.COMMENT, null);
        restricted.markRestricted("admin-1", "Spam");

        assertThatThrownBy(() -> service.createComment(1L, "x", null, 30L, OTHER))
                .isInstanceOf(InvalidParameterException.class);
        assertThatThrownBy(() -> service.createComment(1L, "x", null, 31L, OTHER))
                .isInstanceOf(InvalidParameterException.class);
        assertThatThrownBy(() -> service.createComment(1L, "x", null, 99L, OTHER))
                .isInstanceOf(InvalidParameterException.class);
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void aTopLevelCommentNotifiesThePostAuthor() {
        Comment comment = service.createComment(1L, "Bonjour", null, null, OTHER);

        verify(notificationService).notify(eq("author-1"), eq("member-3"), eq("Karim"), eq(NotificationType.POST_COMMENT),
                eq(1L), eq(comment.getId()), contains("a commenté votre publication"));
    }

    @Test
    void theAuthorCommentingTheirOwnPostSendsNothingUseful() {
        service.createComment(1L, "Précision", null, null, POST_AUTHOR);

        // NotificationService itself skips a recipient who is the actor; the call carries the same id twice.
        verify(notificationService).notify(eq("author-1"), eq("author-1"), anyString(), eq(NotificationType.POST_COMMENT),
                anyLong(), anyLong(), anyString());
    }

    @Test
    void aReplyNotifiesTheParentAuthorAndThePostAuthor() {
        existing(10L, "member-2", "Ali", CommentKind.COMMENT, null);

        Comment reply = service.createComment(1L, "D'accord", null, 10L, OTHER);

        verify(notificationService).notify(eq("member-2"), eq("member-3"), eq("Karim"), eq(NotificationType.COMMENT_REPLY),
                eq(1L), eq(reply.getId()), anyString());
        verify(notificationService).notify(eq("author-1"), eq("member-3"), eq("Karim"), eq(NotificationType.POST_COMMENT),
                eq(1L), eq(reply.getId()), anyString());
    }

    @Test
    void aReplyToThePostAuthorsCommentNotifiesThemOnce() {
        existing(10L, "author-1", "Sarra", CommentKind.COMMENT, null);

        service.createComment(1L, "Oui", null, 10L, OTHER);

        verify(notificationService).notify(eq("author-1"), anyString(), anyString(), eq(NotificationType.COMMENT_REPLY),
                anyLong(), anyLong(), anyString());
        verify(notificationService, never()).notify(anyString(), anyString(), anyString(), eq(NotificationType.POST_COMMENT),
                anyLong(), anyLong(), anyString());
    }

    @SuppressWarnings("unchecked")
    @Test
    void aPrecisionRequestIsANestedReplyAndNotifiesTheSuggesters() {
        existing(10L, "member-2", "Ali", CommentKind.COMMENT, null);

        Comment request = service.createPrecisionRequest(1L, "author-1", "Sarra", 10L, "Quelle succursale ?",
                List.of("member-2", "member-4"), "Café Roma");

        assertThat(request.getKind()).isEqualTo(CommentKind.PRECISION_REQUEST);
        assertThat(request.getParentId()).isEqualTo(10L);
        assertThat(request.getAuthorId()).isEqualTo("author-1");
        ArgumentCaptor<Collection<String>> recipients = ArgumentCaptor.forClass(Collection.class);
        verify(notificationService).notifyAll(recipients.capture(), eq("author-1"), eq("Sarra"),
                eq(NotificationType.PRECISION_REQUEST), eq(1L), eq(request.getId()), contains("« Café Roma »"));
        assertThat(recipients.getValue()).containsExactly("member-2", "member-4");
        verify(changeNotifier).postChanged(1L);
    }

    @Test
    void aPrecisionRequestWithoutAUsableParentIsTopLevel() {
        Comment request = service.createPrecisionRequest(1L, "author-1", "Sarra", 77L, "Précisez ?",
                List.of("member-2"), null);

        assertThat(request.getParentId()).isNull();
        verify(notificationService).notifyAll(anyCollection(), eq("author-1"), eq("Sarra"),
                eq(NotificationType.PRECISION_REQUEST), eq(1L), eq(request.getId()), contains("le lieu que vous avez proposé"));
    }

    @Test
    void onlyThePostAuthorCanAskForPrecision() {
        assertThatThrownBy(() -> service.createPrecisionRequest(1L, "member-3", "Karim", null, "?", List.of(), "X"))
                .isInstanceOf(ForbiddenException.class);
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void deletingACommentRemovesItsRepliesFirst() {
        Comment root = existing(10L, "member-2", "Ali", CommentKind.COMMENT, null);
        Comment request = existing(20L, "author-1", "Sarra", CommentKind.PRECISION_REQUEST, 10L);
        Comment answer = existing(21L, "member-2", "Ali", CommentKind.PRECISION_RESPONSE, 20L);
        Comment unrelated = existing(30L, "member-3", "Karim", CommentKind.COMMENT, null);
        when(commentRepository.findAllByPostIdOrderByCreatedAtAsc(1L)).thenReturn(List.of(root, request, answer, unrelated));

        service.deleteComment(1L, 10L, SUGGESTER);

        var order = inOrder(commentRepository);
        order.verify(commentRepository).delete(answer);
        order.verify(commentRepository).delete(request);
        order.verify(commentRepository).delete(root);
        verify(commentRepository, never()).delete(unrelated);
        verify(mediaService).deleteMediaOfComment(21L);
        verify(mediaService).deleteMediaOfComment(20L);
    }
}
