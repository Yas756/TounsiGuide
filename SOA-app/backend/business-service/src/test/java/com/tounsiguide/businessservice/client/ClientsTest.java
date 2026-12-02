package com.tounsiguide.businessservice.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sun.net.httpserver.HttpServer;
import com.tounsiguide.businessservice.client.feign.CommunityFeignClient;
import com.tounsiguide.businessservice.client.feign.IdentityFeignClient;
import com.tounsiguide.businessservice.client.feign.LocationFeignClient;
import com.tounsiguide.businessservice.common.error.ConflictException;
import com.tounsiguide.businessservice.common.error.DependencyUnavailableException;
import feign.Feign;
import feign.RequestInterceptor;
import feign.codec.Decoder;
import feign.codec.Encoder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.openfeign.support.SpringMvcContract;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The three clients against a stub HTTP server: paths, internal token, 404 and "service down" handling. */
class ClientsTest {

    private static final String TOKEN = "test-internal-token";

    private HttpServer server;
    private final List<String> received = new CopyOnWriteArrayList<>();
    /** path + query -> [status, body] */
    private final Map<String, Object[]> answers = new ConcurrentHashMap<>();

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String uri = exchange.getRequestURI().getPath() + (query == null ? "" : "?" + query);
            received.add(exchange.getRequestMethod() + " " + uri + " " + exchange.getRequestHeaders().getFirst("X-Internal-Token"));
            exchange.getRequestBody().readAllBytes();
            Object[] answer = answers.getOrDefault(uri, new Object[]{404, ""});
            byte[] body = ((String) answer[1]).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders((int) answer[0], body.length == 0 ? -1 : body.length);
            if (body.length > 0) {
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(body);
                }
            }
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private RequestInterceptor tokenInterceptor() {
        return template -> template.header("X-Internal-Token", TOKEN);
    }

    private <T> T feignClient(Class<T> clazz) {
        return buildFeign().target(clazz, url());
    }

    private <T> T feignClient(Class<T> clazz, String baseUrl) {
        return buildFeign().target(clazz, baseUrl);
    }

    private Feign.Builder buildFeign() {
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
        return Feign.builder()
                .contract(new SpringMvcContract())
                .encoder(encoder)
                .decoder(decoder)
                .requestInterceptor(tokenInterceptor())
                .dismiss404();
    }

    /** A port where nothing listens. */
    private static final String DOWN = "http://127.0.0.1:1";

    @Test
    void locationClientReadsALocationWithTheTokenAnd404IsEmpty() {
        answers.put("/api/v1/locations/14", new Object[]{200,
                "{\"id\":14,\"name\":\"Café\",\"city\":\"Tunis\",\"address\":null,\"category\":\"cafe\",\"aliases\":[]}"});
        LocationClient client = new LocationClient(feignClient(LocationFeignClient.class));

        assertThat(client.findLocation(14L)).get().extracting(LocationClient.LocationSnapshot::name).isEqualTo("Café");
        assertThat(client.findLocation(99L)).isEmpty();
        assertThat(received).containsExactly("GET /api/v1/locations/14 " + TOKEN, "GET /api/v1/locations/99 " + TOKEN);
    }

    @Test
    void locationClientReadsEveryPageOfConfirmedPostIds() {
        answers.put("/api/v1/locations/14/posts?page=0&size=100", new Object[]{200,
                "{\"content\":[9,8],\"page\":0,\"size\":100,\"totalElements\":3,\"totalPages\":2}"});
        answers.put("/api/v1/locations/14/posts?page=1&size=100", new Object[]{200,
                "{\"content\":[3],\"page\":1,\"size\":100,\"totalElements\":3,\"totalPages\":2}"});

        assertThat(new LocationClient(feignClient(LocationFeignClient.class)).confirmedPostIds(14L)).containsExactly(9L, 8L, 3L);
    }

    @Test
    void locationClientDownIs503() {
        LocationClient client = new LocationClient(feignClient(LocationFeignClient.class, DOWN));

        assertThatThrownBy(() -> client.findLocation(14L)).isInstanceOf(DependencyUnavailableException.class)
                .extracting("code").isEqualTo("LOCATION_SERVICE_UNAVAILABLE");
        assertThatThrownBy(() -> client.confirmedPostIds(14L)).isInstanceOf(DependencyUnavailableException.class);
    }

    @Test
    void communityClientReadsPostsInBatchesOfFiftyWithTheToken() {
        String first = String.join(",", IntStream.rangeClosed(1, 50).mapToObj(String::valueOf).toList());
        answers.put("/api/v1/posts/batch?ids=" + first, new Object[]{200,
                "[{\"id\":1,\"content\":\"Bon café\",\"authorId\":\"u\",\"authorName\":\"Sarra\",\"locationId\":14,"
                        + "\"createdAt\":\"2026-10-01T10:00:00Z\",\"publicationStatus\":\"PUBLISHED\",\"media\":[]}]"});
        answers.put("/api/v1/posts/batch?ids=51", new Object[]{200, "[]"});

        List<CommunityClient.PostSnapshot> posts = new CommunityClient(feignClient(CommunityFeignClient.class))
                .findPublishedPosts(IntStream.rangeClosed(1, 51).mapToObj(Long::valueOf).toList());

        assertThat(posts).extracting(CommunityClient.PostSnapshot::content).containsExactly("Bon café");
        assertThat(received).hasSize(2).allMatch(line -> line.endsWith(" " + TOKEN));
    }

    @Test
    void communityClientDownIs503() {
        assertThatThrownBy(() -> new CommunityClient(feignClient(CommunityFeignClient.class, DOWN)).findPublishedPosts(List.of(1L)))
                .isInstanceOf(DependencyUnavailableException.class)
                .extracting("code").isEqualTo("COMMUNITY_SERVICE_UNAVAILABLE");
    }

    @Test
    void identityClientGrantsTheRoleWithTheToken() {
        answers.put("/internal/users/user-1/roles/BUSINESS_REP", new Object[]{200, "{}"});

        new IdentityClient(feignClient(IdentityFeignClient.class)).grantBusinessRep("user-1");

        assertThat(received).containsExactly("POST /internal/users/user-1/roles/BUSINESS_REP " + TOKEN);
    }

    @Test
    void identityClientUnknownUserIs409AndDownIs503() {
        assertThatThrownBy(() -> new IdentityClient(feignClient(IdentityFeignClient.class)).grantBusinessRep("ghost"))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> new IdentityClient(feignClient(IdentityFeignClient.class, DOWN)).grantBusinessRep("user-1"))
                .isInstanceOf(DependencyUnavailableException.class)
                .extracting("code").isEqualTo("IDENTITY_SERVICE_UNAVAILABLE");
    }
}
