package com.tounsiguide.communityservice.location;

import com.tounsiguide.communityservice.location.feign.LocationFeignClient;
import feign.FeignException;
import org.springframework.stereotype.Component;

/**
 * REST client to the Location &amp; Matching Service (8082). The Community Service no longer stores
 * places: it only keeps a {@code locationId} and checks here that the Location exists.
 *
 * <p>Phase 6 – delegates to {@link LocationFeignClient} (OpenFeign).</p>
 */
@Component
public class LocationClient {

    private final LocationFeignClient feignClient;

    public LocationClient(LocationFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    /**
     * Does nothing when {@code locationId} is null (a post without a place) or the Location exists.
     *
     * @throws UnknownLocationException            when the Location Service answers 404
     * @throws LocationServiceUnavailableException when it cannot be reached
     */
    public void requireExists(Long locationId) {
        if (locationId == null) {
            return;
        }
        try {
            feignClient.checkLocation(locationId);
        } catch (FeignException.NotFound exception) {
            throw new UnknownLocationException(locationId);
        } catch (Exception exception) {
            throw new LocationServiceUnavailableException(exception);
        }
    }
}
