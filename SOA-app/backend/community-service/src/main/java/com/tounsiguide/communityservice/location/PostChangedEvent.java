package com.tounsiguide.communityservice.location;

import java.time.Instant;

/**
 * Domain event published to Kafka topic {@code tounsiguide.post-events} (Phase 8)
 * whenever a post is created, updated, or deleted (or its comments/moderation status change).
 */
public record PostChangedEvent(
        Long postId,
        PostEventType type,
        Long locationId,
        String authorId,
        Instant occurredAt
) {

    public enum PostEventType {
        CREATED,
        UPDATED,
        DELETED
    }

    public static PostChangedEvent of(Long postId, PostEventType type, Long locationId, String authorId) {
        return new PostChangedEvent(postId, type, locationId, authorId, Instant.now());
    }
}
