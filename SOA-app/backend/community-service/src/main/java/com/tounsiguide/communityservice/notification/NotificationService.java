package com.tounsiguide.communityservice.notification;

import com.tounsiguide.communityservice.common.PageResponse;
import com.tounsiguide.communityservice.common.error.InvalidParameterException;
import com.tounsiguide.communityservice.common.security.CurrentUser;
import com.tounsiguide.communityservice.notification.dto.NotificationResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Notifications of the logged-in member. Other features call {@link #notify} (or {@link #notifyAll}); a member is
 * never notified of their own action. Each member only ever sees and changes their own notifications.
 */
@Service
public class NotificationService {

    static final int MAX_PAGE_SIZE = 50;

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    /** @return the saved notification, or null when the recipient is missing or is the actor */
    @Transactional
    public Notification notify(String recipientId, String actorId, String actorName, NotificationType type,
                               Long postId, Long commentId, String message) {
        if (recipientId == null || recipientId.isBlank() || recipientId.equals(actorId)) {
            return null;
        }
        return repository.save(new Notification(recipientId, actorId, actorName, type, postId, commentId, message));
    }

    /** Notifies each recipient once (duplicates, blanks and the actor are skipped). @return how many were sent */
    @Transactional
    public int notifyAll(Collection<String> recipientIds, String actorId, String actorName, NotificationType type,
                         Long postId, Long commentId, String message) {
        Set<String> unique = new LinkedHashSet<>();
        if (recipientIds != null) {
            recipientIds.stream().filter(Objects::nonNull).map(String::trim).forEach(unique::add);
        }
        int sent = 0;
        for (String recipient : unique) {
            if (notify(recipient, actorId, actorName, type, postId, commentId, message) != null) {
                sent++;
            }
        }
        return sent;
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(CurrentUser user, int page, int size) {
        if (page < 0) {
            throw new InvalidParameterException("page", "page must be 0 or more");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidParameterException("size", "size must be between 1 and " + MAX_PAGE_SIZE);
        }
        return PageResponse.of(
                repository.findByRecipientIdOrderByCreatedAtDescIdDesc(user.id(), PageRequest.of(page, size)),
                NotificationService::toResponse);
    }

    @Transactional(readOnly = true)
    public long unreadCount(CurrentUser user) {
        return repository.countByRecipientIdAndReadFalse(user.id());
    }

    /** 404 for someone else's notification, so the ids of other members' notifications cannot be probed. */
    @Transactional
    public NotificationResponse markRead(Long id, CurrentUser user) {
        Notification notification = repository.findById(id)
                .filter(n -> n.getRecipientId().equals(user.id()))
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + id));
        notification.markRead();
        return toResponse(repository.save(notification));
    }

    @Transactional
    public int markAllRead(CurrentUser user) {
        return repository.markAllRead(user.id(), Instant.now());
    }

    static NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getActorId(), n.getActorName(), n.getPostId(),
                n.getCommentId(), n.getMessage(), n.isRead(), n.getCreatedAt());
    }
}
