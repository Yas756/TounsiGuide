package com.tounsiguide.locationservice.association;

import java.time.Instant;

/**
 * Domain event consumed from Kafka topic {@code tounsiguide.post-events} (Phase 9).
 * Contract documented in {@code docs/api/events.md}.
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
}
