package com.tounsiguide.businessservice.client.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * OpenFeign interface for the Identity Service.
 * URL resolved from {@code tounsiguide.identity.url} (defaults to {@code http://localhost:8083}).
 */
@FeignClient(name = "identity-service", url = "${tounsiguide.identity.url:http://localhost:8083}")
public interface IdentityFeignClient {

    @PostMapping("/internal/users/{id}/roles/BUSINESS_REP")
    void grantBusinessRep(@PathVariable("id") String userId);
}
