package com.tounsiguide.communityservice.location.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * OpenFeign interface for the Location &amp; Matching Service's post-change notification endpoint.
 * URL resolved from {@code tounsiguide.services.location-url} (defaults to {@code http://localhost:8082}).
 *
 * <p>Used by {@link com.tounsiguide.communityservice.location.PostChangeNotifier} to notify that a post changed.</p>
 */
@FeignClient(name = "location-change-notifier", url = "${tounsiguide.services.location-url:http://localhost:8082}")
public interface PostChangeFeignClient {

    @PostMapping("/internal/posts/{postId}/changed")
    void notifyPostChanged(@PathVariable("postId") long postId);
}
