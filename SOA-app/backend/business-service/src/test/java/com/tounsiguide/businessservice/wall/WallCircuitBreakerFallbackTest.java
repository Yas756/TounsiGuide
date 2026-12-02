package com.tounsiguide.businessservice.wall;

import com.tounsiguide.businessservice.audit.AuditEntryRepository;
import com.tounsiguide.businessservice.audit.AuditService;
import com.tounsiguide.businessservice.client.CommunityClient;
import com.tounsiguide.businessservice.client.LocationClient;
import com.tounsiguide.businessservice.client.feign.LocationFeignClient;
import com.tounsiguide.businessservice.common.PageResponse;
import com.tounsiguide.businessservice.common.error.DependencyUnavailableException;
import com.tounsiguide.businessservice.page.BusinessPage;
import com.tounsiguide.businessservice.page.PageAccess;
import com.tounsiguide.businessservice.wall.dto.WallPostResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Phase 7 fallback tests for business-service:
 * - Wall degrades gracefully to empty + temporarilyUnavailable=true when Community Service is unavailable.
 * - LocationClient still maps an open circuit breaker to 503 DependencyUnavailableException.
 */
class WallCircuitBreakerFallbackTest {

    @Test
    void wallReturnsEmptyAndTemporarilyUnavailableWhenCommunityBreakerIsOpen() {
        PageAccess access = mock(PageAccess.class);
        LocationClient locationClient = mock(LocationClient.class);
        CommunityClient communityClient = mock(CommunityClient.class);
        WallVisibilityOverrideRepository overrides = mock(WallVisibilityOverrideRepository.class);
        AuditService audit = mock(AuditService.class);
        AuditEntryRepository auditEntries = mock(AuditEntryRepository.class);

        BusinessPage page = new BusinessPage(14L, "Café", "cafe", null, null, null);
        when(access.activePage(1L)).thenReturn(page);
        when(overrides.findAllByPageIdAndHiddenTrue(1L)).thenReturn(List.of());
        when(locationClient.confirmedPostIds(14L)).thenReturn(List.of(10L, 20L));
        when(communityClient.findPublishedPosts(anyCollection()))
                .thenThrow(new DependencyUnavailableException("COMMUNITY_SERVICE_UNAVAILABLE",
                        "Le service des publications est temporairement indisponible",
                        CallNotPermittedException.createCallNotPermittedException(
                                CircuitBreaker.ofDefaults("community-service"))));

        WallService service = new WallService(access, locationClient, communityClient, overrides, audit, auditEntries);
        PageResponse<WallPostResponse> result = service.wall(1L, null, false, 0, 20);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
        assertThat(result.temporarilyUnavailable()).isTrue();
    }

    @Test
    void locationClientOpenBreakerStillThrows503DependencyUnavailable() {
        LocationFeignClient feign = mock(LocationFeignClient.class);
        CircuitBreaker breaker = CircuitBreaker.ofDefaults("location-service");
        when(feign.findLocation(14L)).thenThrow(CallNotPermittedException.createCallNotPermittedException(breaker));

        LocationClient client = new LocationClient(feign);

        assertThatThrownBy(() -> client.findLocation(14L))
                .isInstanceOf(DependencyUnavailableException.class)
                .extracting("code")
                .isEqualTo("LOCATION_SERVICE_UNAVAILABLE");
    }
}
