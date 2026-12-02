package com.tounsiguide.businessservice.client.feign;

import com.tounsiguide.businessservice.client.LocationClient.IdPage;
import com.tounsiguide.businessservice.client.LocationClient.LocationSnapshot;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * OpenFeign interface for the Location &amp; Matching Service.
 * URL resolved from {@code tounsiguide.location.url} (defaults to {@code http://localhost:8082}).
 */
@FeignClient(name = "location-service", url = "${tounsiguide.location.url:http://localhost:8082}",
        dismiss404 = true)
public interface LocationFeignClient {

    @GetMapping("/api/v1/locations/{id}")
    LocationSnapshot findLocation(@PathVariable("id") long locationId);

    @GetMapping("/api/v1/locations")
    List<LocationSnapshot> findLocations(@RequestParam("ids") String ids);

    @GetMapping("/api/v1/locations/{id}/posts")
    IdPage findConfirmedPostIds(@PathVariable("id") long locationId,
                                @RequestParam("page") int page,
                                @RequestParam("size") int size);
}
