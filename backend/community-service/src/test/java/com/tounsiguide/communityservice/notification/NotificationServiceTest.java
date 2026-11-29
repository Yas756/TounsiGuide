package com.tounsiguide.communityservice.notification;

import com.tounsiguide.communityservice.common.error.InvalidParameterException;
import com.tounsiguide.communityservice.common.security.CurrentUser;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final CurrentUser ALI = new CurrentUser("member-2", "Ali", Set.of("MEMBER"));

    @Mock
    private NotificationRepository repository;

    @InjectMocks
    private NotificationService service;

    @Test
    void nobodyIsNotifiedOfTheirOwnAction() {
        assertThat(service.notify("author-1", "author-1", "Sarra", NotificationType.COMMENT_REPLY, 1L, 2L, "x")).isNull();
        assertThat(service.notify(null, "author-1", "Sarra", NotificationType.COMMENT_REPLY, 1L, 2L, "x")).isNull();
        verify(repository, never()).save(any());
    }

    @Test
    void notifyAllSendsOncePerRecipientAndSkipsTheActor() {
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int sent = service.notifyAll(Arrays.asList("member-2", "member-2", null, "author-1", "member-4"), "author-1",
                "Sarra", NotificationType.PRECISION_REQUEST, 1L, 20L, "Sarra vous demande une précision.");

        assertThat(sent).isEqualTo(2);
        verify(repository, times(2)).save(any(Notification.class));
    }

    @Test
    void aLongMessageIsCut() {
        Notification n = new Notification("r", null, null, NotificationType.COMMENT_REPLY, 1L, null, "a".repeat(600));
        assertThat(n.getMessage()).hasSize(Notification.MAX_MESSAGE_LENGTH);
        assertThat(n.isRead()).isFalse();
    }

    @Test
    void aMemberListsOnlyTheirNotifications() {
        Notification n = new Notification("member-2", "author-1", "Sarra", NotificationType.PRECISION_REQUEST, 1L, 20L, "m");
        when(repository.findByRecipientIdOrderByCreatedAtDescIdDesc(eq("member-2"), any()))
                .thenReturn(new PageImpl<>(List.of(n), PageRequest.of(0, 20), 1));

        var page = service.list(ALI, 0, 20);

        assertThat(page.content()).singleElement().satisfies(r -> {
            assertThat(r.type()).isEqualTo(NotificationType.PRECISION_REQUEST);
            assertThat(r.postId()).isEqualTo(1L);
            assertThat(r.commentId()).isEqualTo(20L);
            assertThat(r.read()).isFalse();
        });
        assertThatThrownBy(() -> service.list(ALI, 0, 500)).isInstanceOf(InvalidParameterException.class);
    }

    @Test
    void markingSomeoneElsesNotificationAnswers404() {
        Notification other = new Notification("member-9", null, null, NotificationType.COMMENT_REPLY, 1L, 2L, "m");
        when(repository.findById(5L)).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> service.markRead(5L, ALI)).isInstanceOf(EntityNotFoundException.class);
        assertThat(other.isRead()).isFalse();
    }

    @Test
    void markingOwnNotificationReadSetsTheDate() {
        Notification mine = new Notification("member-2", null, null, NotificationType.COMMENT_REPLY, 1L, 2L, "m");
        when(repository.findById(5L)).thenReturn(Optional.of(mine));
        when(repository.save(mine)).thenReturn(mine);

        assertThat(service.markRead(5L, ALI).read()).isTrue();
        assertThat(mine.getReadAt()).isNotNull();
    }

    @Test
    void unreadCountAndReadAllUseTheCurrentMember() {
        when(repository.countByRecipientIdAndReadFalse("member-2")).thenReturn(3L);
        when(repository.markAllRead(eq("member-2"), any())).thenReturn(3);

        assertThat(service.unreadCount(ALI)).isEqualTo(3L);
        assertThat(service.markAllRead(ALI)).isEqualTo(3);
    }
}
