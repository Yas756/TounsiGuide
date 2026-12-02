package com.tounsiguide.locationservice.location;

import com.tounsiguide.locationservice.location.dto.LocationResponse;
import org.springframework.stereotype.Component;

@Component
public class LocationMapper {

    public LocationResponse toResponse(Location location) {
        return toResponse(location, false);
    }

    /** @param needsVerification see {@link LocationResponse#needsVerification()} */
    public LocationResponse toResponse(Location location, boolean needsVerification) {
        return new LocationResponse(
                location.getId(),
                location.getName(),
                location.getCity(),
                location.getAddress(),
                location.getLatitude(),
                location.getLongitude(),
                location.getCategory(),
                location.getSource(),
                location.getAliases().stream().map(LocationAlias::getAlias).toList(),
                location.getCreatedAt(),
                needsVerification
        );
    }
}
