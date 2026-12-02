package com.tounsiguide.communityservice.location;

import com.tounsiguide.communityservice.location.feign.LocationFeignClient;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

/**
 * Phase 7 fallback test for community-service:
 * When the location-service circuit breaker is open, requireExists throws LocationServiceUnavailableException (503).
 */
class LocationCircuitBreakerFallbackTest {

    @Test
    void openCircuitBreakerThrowsLocationServiceUnavailableException() {
        LocationFeignClient feign = mock(LocationFeignClient.class);
        CircuitBreaker breaker = CircuitBreaker.ofDefaults("location-service");
        doThrow(CallNotPermittedException.createCallNotPermittedException(breaker))
                .when(feign).checkLocation(12L);

        LocationClient client = new LocationClient(feign);

        assertThatThrownBy(() -> client.requireExists(12L))
                .isInstanceOf(LocationServiceUnavailableException.class);
    }
}
