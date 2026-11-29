package com.tounsiguide.locationservice.location.dto;

import com.tounsiguide.locationservice.location.LocationSource;

import java.time.Instant;
import java.util.List;

/** A Location as returned by the API. */
public record LocationResponse(
        Long id,
        String name,
        String city,
        String address,
        Double latitude,
        Double longitude,
        String category,
        LocationSource source,
        List<String> aliases,
        Instant createdAt,
        /**
         * Note 3: the Location's best live association scores below the unresolved threshold (50 by default) and no
         * administrator settled it, so it is shown as "Unresolved · Needs verification". False for a Location no post
         * is linked to yet. The score itself is never sent.
         */
        boolean needsVerification
) {

    /** A Location with no verification flag (tests and older call sites). */
    public LocationResponse(Long id, String name, String city, String address, Double latitude, Double longitude,
                            String category, LocationSource source, List<String> aliases, Instant createdAt) {
        this(id, name, city, address, latitude, longitude, category, source, aliases, createdAt, false);
    }
}
