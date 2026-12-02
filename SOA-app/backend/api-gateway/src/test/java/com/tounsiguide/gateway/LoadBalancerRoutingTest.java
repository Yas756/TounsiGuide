package com.tounsiguide.gateway;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 4: verifies that {@code lb://} route URIs resolve through Spring Cloud LoadBalancer when instances
 * are available, and return {@code 503 SERVICE_UNAVAILABLE} in the common error format when no instance exists.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoadBalancerRoutingTest {

    private static final StubServer COMMUNITY = new StubServer("lb-community-ok");

    @LocalServerPort
    private int port;

    private final HttpClient http = HttpClient.newHttpClient();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("eureka.client.enabled", () -> "false");
        registry.add("tounsiguide.services.community-url", () -> "lb://community-service");
        registry.add("tounsiguide.services.location-url", () -> "lb://location-service");
        registry.add("tounsiguide.services.identity-url", () -> "lb://identity-service");
        registry.add("tounsiguide.services.business-url", () -> "lb://business-service");
        registry.add("spring.cloud.discovery.client.simple.instances.community-service[0].uri", COMMUNITY::url);
    }

    @AfterAll
    static void stopBackend() {
        COMMUNITY.stop();
    }

    @Test
    void lbUriResolvesRegisteredInstanceThroughLoadBalancer() throws Exception {
        HttpResponse<String> response = http.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/posts")).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("lb-community-ok");
    }

    @Test
    void lbUriWithNoInstanceReturns503InCommonErrorFormat() throws Exception {
        HttpResponse<String> response = http.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/locations?query=tunis")).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertThat(response.statusCode()).isEqualTo(503);
        assertThat(response.headers().firstValue("Content-Type"))
                .hasValueSatisfying(v -> assertThat(v).contains("application/json"));
        assertThat(response.body())
                .contains("\"status\":503", "\"code\":\"SERVICE_UNAVAILABLE\"", "\"path\":\"/api/v1/locations\"", "\"details\":{}")
                .doesNotContain("trace", "Exception");
    }

    private static final class StubServer {
        private final HttpServer server;

        StubServer(String body) {
            try {
                server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            server.createContext("/", exchange -> {
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            });
            server.start();
        }

        String url() {
            return "http://127.0.0.1:" + server.getAddress().getPort();
        }

        void stop() {
            server.stop(0);
        }
    }
}
