package com.tounsiguide.communityservice.location.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * OpenFeign interface for the Location &amp; Matching Service.
 * URL resolved from {@code tounsiguide.services.location-url} (defaults to {@code http://localhost:8082}).
 *
 * <p>Used by {@link com.tounsiguide.communityservice.location.LocationClient} to check that a locationId exists.</p>
 */
@FeignClient(name = "location-service", url = "${tounsiguide.services.location-url:http://localhost:8082}")
public interface LocationFeignClient {

    @GetMapping("/api/v1/locations/{id}")
    void checkLocation(@PathVariable("id") long locationId);
}
