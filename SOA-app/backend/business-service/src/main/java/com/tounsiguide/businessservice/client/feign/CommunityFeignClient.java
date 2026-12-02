package com.tounsiguide.businessservice.client.feign;

import com.tounsiguide.businessservice.client.CommunityClient.PostSnapshot;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * OpenFeign interface for the Community Service.
 * URL resolved from {@code tounsiguide.community.url} (defaults to {@code http://localhost:8081}).
 */
@FeignClient(name = "community-service", url = "${tounsiguide.community.url:http://localhost:8081}",
        dismiss404 = true)
public interface CommunityFeignClient {

    @GetMapping("/api/v1/posts/batch")
    List<PostSnapshot> findPostsBatch(@RequestParam("ids") String ids);
}
