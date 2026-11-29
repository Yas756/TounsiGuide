package com.tounsiguide.communityservice.media;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Why an image was uploaded when it is not a photo of a post or comment: the picture of a profile (Identity
 * Service) or one of the images of an official page (Business Service). Those services only keep the media id.
 * Such images are JPEG, PNG or WebP only, at most 5 MB, never purged by {@link MediaCleanupJob} and never attachable
 * to a post or a comment.
 */
public enum MediaPurpose {
    AVATAR,
    PAGE_LOGO,
    PAGE_COVER,
    PAGE_BACKGROUND;

    /** The value of {@code ?purpose=} (case-insensitive); empty when absent or blank. */
    public static Optional<MediaPurpose> parse(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String wanted = value.trim().toUpperCase(Locale.ROOT);
        return Optional.of(Arrays.stream(values())
                .filter(purpose -> purpose.name().equals(wanted))
                .findFirst()
                .orElseThrow(() -> new MediaValidationException("purpose", MediaService.UNKNOWN_PURPOSE)));
    }
}
