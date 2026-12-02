package com.tounsiguide.locationservice.community.feign;

import com.tounsiguide.locationservice.community.CommunityClient.CommentSnapshot;
import com.tounsiguide.locationservice.community.CommunityClient.PostPage;
import com.tounsiguide.locationservice.community.CommunityClient.PostSnapshot;
import com.tounsiguide.locationservice.community.CommunityClient.PrecisionRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * OpenFeign interface for the Community Service.
 * URL resolved from {@code tounsiguide.community.url} (defaults to {@code http://localhost:8081}).
 */
@FeignClient(name = "community-service", url = "${tounsiguide.community.url:http://localhost:8081}",
        dismiss404 = true)
public interface CommunityFeignClient {

    @GetMapping("/api/v1/posts/{id}")
    PostSnapshot findPost(@PathVariable("id") long postId);

    @GetMapping("/api/v1/posts/{id}/comments")
    List<CommentSnapshot> findComments(@PathVariable("id") long postId);

    @GetMapping("/api/v1/posts")
    PostPage findPosts(@RequestParam("page") int page, @RequestParam("size") int size);

    @PostMapping("/internal/posts/{id}/precision-requests")
    CommentSnapshot createPrecisionRequest(@PathVariable("id") long postId,
                                           @RequestBody PrecisionRequest request);
}
