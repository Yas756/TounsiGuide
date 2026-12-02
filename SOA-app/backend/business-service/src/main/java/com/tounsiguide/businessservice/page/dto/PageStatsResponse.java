package com.tounsiguide.businessservice.page.dto;

import java.time.Instant;
import java.util.List;

/**
 * Key figures of one page for its members and administrators (representative dashboard).
 *
 * @param ratingAverage      average stars rounded to 0.1, null without ratings
 * @param ratingDistribution number of 1-star … 5-star ratings
 * @param wallPostCount      posts visible on the wall, null when the Location Service did not answer
 * @param hiddenPostCount    posts hidden from the wall by a member
 * @param lastUpdatedAt      last change of the official information or branding
 * @param lastActivityAt     last entry of the page history (any action), null without history
 */
public record PageStatsResponse(
        Long pageId,
        Double ratingAverage,
        long ratingCount,
        List<Long> ratingDistribution,
        Long wallPostCount,
        long hiddenPostCount,
        long memberCount,
        Instant lastUpdatedAt,
        Instant lastActivityAt
) {
}
