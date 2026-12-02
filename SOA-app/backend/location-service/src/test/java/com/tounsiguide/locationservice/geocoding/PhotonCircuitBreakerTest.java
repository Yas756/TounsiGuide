package com.tounsiguide.locationservice.geocoding;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 7 fallback test for location-service -> Photon:
 * Repeated failures trip the "photon" circuit breaker to OPEN and return empty results instead of throwing.
 */
class PhotonCircuitBreakerTest {

    @Test
    void photonFailureOpensCircuitBreakerAndReturnsEmptyResults() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50)
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .waitDurationInOpenState(Duration.ofSeconds(10))
                .build();
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);

        GeocodingProperties props = new GeocodingProperties(
                "photon",
                "fr",
                Duration.ofMillis(300),
                Duration.ZERO,
                "TounsiGuide-Test",
                new GeocodingProperties.Photon("http://127.0.0.1:1", "7.5,30.2,11.6,37.6")
        );
        PhotonGeocodingProvider provider = new PhotonGeocodingProvider(props, registry);

        // 5 distinct queries -> 5 failures -> breaker transitions to OPEN
        for (int i = 0; i < 5; i++) {
            List<GeocodedPlace> res = provider.search("tunis-" + i, 5, null, null);
            assertThat(res).isEmpty();
        }

        CircuitBreaker breaker = registry.circuitBreaker("photon");
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // Once OPEN, calls immediately return empty results without throwing
        assertThat(provider.search("tunis-after-open", 5, null, null)).isEmpty();
        assertThat(provider.reverse(36.8, 10.1)).isEmpty();
    }
}
