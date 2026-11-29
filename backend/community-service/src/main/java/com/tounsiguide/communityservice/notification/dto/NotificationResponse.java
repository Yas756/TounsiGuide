package com.tounsiguide.communityservice.notification.dto;

import com.tounsiguide.communityservice.notification.NotificationType;

import java.time.Instant;

/** A notification as shown in the bell list. {@code postId}/{@code commentId} tell the front end where to go. */
public record NotificationResponse(
        Long id,
        NotificationType type,
        String actorId,
        String actorName,
        Long postId,
        Long commentId,
        String message,
        boolean read,
        Instant createdAt
) {
}
