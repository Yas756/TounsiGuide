package com.tounsiguide.locationservice.matching.analysis;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * OpenFeign client for the Python FastAPI {@code matching-service} ({@code services/matching-py}).
 */
@FeignClient(
        name = "matching-service",
        url = "${tounsiguide.analysis.remote-url:http://localhost:8090}"
)
public interface MatchingFeignClient {

    @PostMapping("/api/v1/analyze")
    AnalysisResult analyze(@RequestBody AnalysisContext context);
}
