package com.tounsiguide.gateway;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 7 fallback test for api-gateway:
 * Repeated failures to an unreachable downstream open the route's Resilience4j CircuitBreaker
 * and forward to /fallback/service-unavailable with 503 SERVICE_UNAVAILABLE.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "tounsiguide.services.community-url=http://127.0.0.1:1"
})
class CircuitBreakerFallbackTest {

    @LocalServerPort
    private int port;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Test
    @SuppressWarnings("unchecked")
    void unreachableCommunityServiceOpensCircuitBreakerAndReturns503Fallback() {
        RestClient client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultStatusHandler(status -> true, (req, res) -> {})
                .build();

        for (int i = 0; i < 6; i++) {
            ResponseEntity<Map> response = client.get().uri("/api/v1/posts").retrieve().toEntity(Map.class);
            assertThat(response.getStatusCode().value()).isEqualTo(503);
            assertThat(response.getBody()).containsEntry("code", "SERVICE_UNAVAILABLE");
            assertThat(response.getBody()).containsEntry("status", 503);
        }

        CircuitBreaker breaker = circuitBreakerRegistry.circuitBreaker("community-service");
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
    }
}
