package com.tounsiguide.businessservice.page.dto;

import com.tounsiguide.businessservice.client.LocationClient.LocationSnapshot;
import com.tounsiguide.businessservice.page.BusinessPage;
import com.tounsiguide.businessservice.page.PageRole;
import com.tounsiguide.businessservice.page.PageStatus;

import java.time.Instant;

/**
 * A business page. {@code location} comes from the Location Service (null when it cannot be reached);
 * {@code member}/{@code memberRole} describe the caller (false/null for a visitor).
 * The branding fields ({@code logoUrl}, {@code coverUrl}, {@code backgroundUrl}: paths of media files on the Gateway;
 * {@code themeColor}, {@code backgroundColor}: #RRGGBB; {@code tagline}) are null when not customized.
 */
public record BusinessPageResponse(
        Long id,
        Long locationId,
        LocationInfo location,
        String name,
        String description,
        String openingHours,
        String phone,
        String email,
        String website,
        String address,
        PageStatus status,
        Instant verifiedAt,
        Instant createdAt,
        Instant updatedAt,
        boolean member,
        PageRole memberRole,
        /** Star ratings (S3-US12): average rounded to 0.1 (null without ratings) and number of ratings. */
        Double ratingAverage,
        long ratingCount,
        String logoUrl,
        String coverUrl,
        String backgroundUrl,
        String themeColor,
        String backgroundColor,
        String tagline
) {

    public BusinessPageResponse(Long id, Long locationId, LocationInfo location, String name, String description,
                                String openingHours, String phone, String email, String website, String address,
                                PageStatus status, Instant verifiedAt, Instant createdAt, Instant updatedAt,
                                boolean member, PageRole memberRole) {
        this(id, locationId, location, name, description, openingHours, phone, email, website, address, status,
                verifiedAt, createdAt, updatedAt, member, memberRole, null, 0, null, null, null, null, null, null);
    }

    public static BusinessPageResponse from(BusinessPage page, LocationSnapshot location, PageRole memberRole) {
        return new BusinessPageResponse(page.getId(), page.getLocationId(), LocationInfo.from(location), page.getName(),
                page.getDescription(), page.getOpeningHours(), page.getPhone(), page.getEmail(), page.getWebsite(),
                page.getAddress(), page.getStatus(), page.getVerifiedAt(), page.getCreatedAt(), page.getUpdatedAt(),
                memberRole != null, memberRole, null, 0,
                mediaUrl(page.getLogoMediaId()), mediaUrl(page.getCoverMediaId()), mediaUrl(page.getBackgroundMediaId()),
                page.getThemeColor(), page.getBackgroundColor(), page.getTagline());
    }

    /** Path of a community-service media file on the Gateway, or null. */
    public static String mediaUrl(String mediaId) {
        return mediaId == null ? null : "/api/v1/media/" + mediaId + "/file";
    }

    /** Same, with the star ratings of the page. */
    public BusinessPageResponse withRating(double[] averageAndCount) {
        if (averageAndCount == null) return this;
        return new BusinessPageResponse(id, locationId, location, name, description, openingHours, phone, email,
                website, address, status, verifiedAt, createdAt, updatedAt, member, memberRole,
                averageAndCount[0], (long) averageAndCount[1], logoUrl, coverUrl, backgroundUrl, themeColor,
                backgroundColor, tagline);
    }

    public record LocationInfo(Long id, String name, String city, String address, String category) {

        static LocationInfo from(LocationSnapshot location) {
            return location == null ? null
                    : new LocationInfo(location.id(), location.name(), location.city(), location.address(),
                    location.category());
        }
    }
}
