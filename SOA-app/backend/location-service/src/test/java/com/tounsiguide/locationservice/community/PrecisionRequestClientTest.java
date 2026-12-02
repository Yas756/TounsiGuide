package com.tounsiguide.locationservice.community;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpServer;
import com.tounsiguide.locationservice.common.security.ForbiddenException;
import com.tounsiguide.locationservice.community.feign.CommunityFeignClient;
import feign.Feign;
import feign.RequestInterceptor;
import feign.codec.Decoder;
import feign.codec.Encoder;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.openfeign.support.SpringMvcContract;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The precision request is posted to the Community Service's internal endpoint with the internal token (Note 1). */
class PrecisionRequestClientTest {

    private HttpServer server;
    private final List<String> bodies = new CopyOnWriteArrayList<>();
    private final List<String> paths = new CopyOnWriteArrayList<>();
    private final List<String> tokens = new CopyOnWriteArrayList<>();
    private final AtomicInteger status = new AtomicInteger(201);

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/internal/posts", exchange -> {
            paths.add(exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath());
            tokens.add(String.valueOf(exchange.getRequestHeaders().getFirst("X-Internal-Token")));
            bodies.add(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] bytes = ("{\"id\":501,\"postId\":12,\"content\":\"Which branch?\",\"authorId\":\"author-1\","
                    + "\"kind\":\"PRECISION_REQUEST\",\"parentId\":88}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status.get(), bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private CommunityFeignClient feignClient() {
        Encoder encoder = (object, bodyType, template) -> {
            try {
                template.header("Content-Type", "application/json");
                template.body(MAPPER.writeValueAsBytes(object), StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        Decoder decoder = (response, type) -> {
            if (response.body() == null) {
                return null;
            }
            try (var is = response.body().asInputStream()) {
                return MAPPER.readValue(is, MAPPER.constructType(type));
            }
        };
        RequestInterceptor tokenInterceptor = template -> template.header("X-Internal-Token", "test-internal-token");
        return Feign.builder()
                .contract(new SpringMvcContract())
                .encoder(encoder)
                .decoder(decoder)
                .requestInterceptor(tokenInterceptor)
                .target(CommunityFeignClient.class, "http://127.0.0.1:" + server.getAddress().getPort());
    }

    private CommunityClient client() {
        return new CommunityClient(feignClient());
    }

    private static CommunityClient.PrecisionRequest request() {
        return new CommunityClient.PrecisionRequest("author-1", "Sarra", 88L, "Which branch?", List.of("member-1"),
                "Café Roma");
    }

    @Test
    void postsTheRequestAndReturnsTheNewCommentId() {
        Long id = client().createPrecisionRequest(12L, request());

        assertThat(id).isEqualTo(501L);
        assertThat(paths).containsExactly("POST /internal/posts/12/precision-requests");
        assertThat(tokens).containsOnly("test-internal-token");
        assertThat(bodies.getFirst()).contains("\"parentCommentId\":88", "\"suggesterIds\":[\"member-1\"]",
                "\"locationName\":\"Café Roma\"");
    }

    @Test
    void notFoundAndForbiddenAreTranslated() {
        status.set(404);
        assertThatThrownBy(() -> client().createPrecisionRequest(12L, request())).isInstanceOf(EntityNotFoundException.class);
        status.set(403);
        assertThatThrownBy(() -> client().createPrecisionRequest(12L, request())).isInstanceOf(ForbiddenException.class);
        status.set(500);
        assertThatThrownBy(() -> client().createPrecisionRequest(12L, request()))
                .isInstanceOf(CommunityServiceUnavailableException.class);
    }
}
