package com.tounsiguide.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;

import java.io.UncheckedIOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;

import static org.assertj.core.api.Assertions.assertThat;

class ServiceUnavailableFilterTest {

    @Test
    void aConnectionProblemDeepInTheCausesIsFound() {
        ConnectException refused = new ConnectException("Connection refused");
        RuntimeException wrapped = new IllegalStateException("proxy failed", new UncheckedIOException(refused));

        assertThat(ServiceUnavailableFilter.unreachable(wrapped)).isSameAs(refused);
    }

    @Test
    void aNoRouteToHostProblemIsFound() {
        NoRouteToHostException noRoute = new NoRouteToHostException("No route to host");
        RuntimeException wrapped = new RuntimeException(noRoute);

        assertThat(ServiceUnavailableFilter.unreachable(wrapped)).isSameAs(noRoute);
    }

    @Test
    void loadBalancerMissingInstance503IsFound() {
        HttpServerErrorException noInstance = HttpServerErrorException.create(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Unable to find instance for community-service",
                org.springframework.http.HttpHeaders.EMPTY,
                new byte[0],
                null
        );

        assertThat(ServiceUnavailableFilter.unreachable(noInstance)).isSameAs(noInstance);
    }

    @Test
    void otherErrorsAreLeftToTheNormalHandling() {
        assertThat(ServiceUnavailableFilter.unreachable(new IllegalStateException("bug"))).isNull();
        assertThat(ServiceUnavailableFilter.unreachable(new RuntimeException(new NullPointerException()))).isNull();
        assertThat(ServiceUnavailableFilter.unreachable(
                HttpServerErrorException.create(HttpStatus.INTERNAL_SERVER_ERROR, "boom",
                        org.springframework.http.HttpHeaders.EMPTY, new byte[0], null))).isNull();
    }
}
