package com.tounsiguide.gateway.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtAuthFilterTest {

    private static final String SECRET = "test-secret-test-secret-test-secret-1234";
    private static final String ISSUER = "tounsiguide-identity";
    private static final String INTERNAL_TOKEN = "test-internal-token";

    private final JwtAuthFilter filter = new JwtAuthFilter(SECRET, ISSUER, INTERNAL_TOKEN);

    private String token(String secret, String issuer, Instant expiresAt) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject("user-1")
                .claim("name", "Sarra Ben Ahmed é")
                .claim("roles", List.of("ADMIN", "MEMBER"))
                .issueTime(new Date())
                .expirationTime(Date.from(expiresAt))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(secret.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }

    private String validToken() throws Exception {
        return token(SECRET, ISSUER, Instant.now().plusSeconds(600));
    }

    private MockHttpServletResponse run(MockHttpServletRequest request, MockFilterChain chain) throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, chain);
        return response;
    }

    @Test
    void aValidTokenGivesTheServicesTheUserIdentity() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + validToken());
        MockFilterChain chain = new MockFilterChain();

        MockHttpServletResponse response = run(request, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();
        assertThat(forwarded).isNotNull();
        assertThat(forwarded.getHeader("X-User-Id")).isEqualTo("user-1");
        assertThat(forwarded.getHeader("X-User-Roles")).isEqualTo("ADMIN,MEMBER");
        assertThat(URLDecoder.decode(forwarded.getHeader("X-User-Name"), StandardCharsets.UTF_8))
                .isEqualTo("Sarra Ben Ahmed é");
    }

    @Test
    void headersForgedByTheClientAreReplaced() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + validToken());
        request.addHeader("X-User-Id", "someone-else");
        request.addHeader("x-user-roles", "ADMIN");
        MockFilterChain chain = new MockFilterChain();

        run(request, chain);

        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();
        assertThat(forwarded.getHeader("X-User-Id")).isEqualTo("user-1");
        assertThat(java.util.Collections.list(forwarded.getHeaders("X-User-Id"))).containsExactly("user-1");
    }

    @Test
    void publicReadsPassWithoutTokenAndForgedHeadersAreRemoved() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/posts");
        request.addHeader("X-User-Id", "someone-else");
        request.addHeader("X-User-Roles", "ADMIN");
        MockFilterChain chain = new MockFilterChain();

        MockHttpServletResponse response = run(request, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();
        assertThat(forwarded.getHeader("X-User-Id")).isNull();
        assertThat(forwarded.getHeader("X-User-Roles")).isNull();
        assertThat(java.util.Collections.list(forwarded.getHeaderNames()))
                .noneMatch(name -> name.toLowerCase().startsWith("x-user-"));
    }

    @Test
    void writingWithoutATokenIsRefused() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        MockFilterChain chain = new MockFilterChain();

        MockHttpServletResponse response = run(request, chain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(chain.getRequest()).isNull();
        assertThat(response.getContentAsString()).contains("\"code\":\"UNAUTHORIZED\"");
    }

    @Test
    void theUsersRoutesNeedAToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/users/me");

        MockHttpServletResponse response = run(request, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void publicProfilesAreReadableWithoutATokenButNotWritable() throws Exception {
        MockFilterChain chain = new MockFilterChain();
        MockHttpServletResponse read = run(new MockHttpServletRequest("GET", "/api/v1/users/public"), chain);
        assertThat(read.getStatus()).isEqualTo(200);
        assertThat(((HttpServletRequest) chain.getRequest()).getHeader("X-User-Id")).isNull();

        assertThat(run(new MockHttpServletRequest("POST", "/api/v1/users/public"), new MockFilterChain()).getStatus())
                .isEqualTo(401);
        assertThat(run(new MockHttpServletRequest("GET", "/api/v1/users/publicity"), new MockFilterChain()).getStatus())
                .isEqualTo(401);
        assertThat(run(new MockHttpServletRequest("PUT", "/api/v1/users/me/avatar"), new MockFilterChain()).getStatus())
                .isEqualTo(401);
    }

    @Test
    void anExpiredTokenIsRefusedEvenOnAPublicRead() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + token(SECRET, ISSUER, Instant.now().minusSeconds(60)));

        MockHttpServletResponse response = run(request, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void aTokenSignedWithAnotherSecretIsRefused() throws Exception {
        String forged = token("another-secret-another-secret-another-1", ISSUER, Instant.now().plusSeconds(600));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + forged);

        MockHttpServletResponse response = run(request, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void aTokenFromAnotherIssuerIsRefused() throws Exception {
        String foreign = token(SECRET, "someone-else", Instant.now().plusSeconds(600));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + foreign);

        MockHttpServletResponse response = run(request, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void garbageInsteadOfATokenIsRefused() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer not-a-jwt");

        MockHttpServletResponse response = run(request, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void loginAndPreflightNeedNoToken() throws Exception {
        MockFilterChain loginChain = new MockFilterChain();
        MockHttpServletResponse login = run(new MockHttpServletRequest("POST", "/api/v1/auth/login"), loginChain);
        MockFilterChain preflightChain = new MockFilterChain();
        MockHttpServletResponse preflight = run(new MockHttpServletRequest("OPTIONS", "/api/v1/posts"), preflightChain);

        assertThat(login.getStatus()).isEqualTo(200);
        assertThat(loginChain.getRequest()).isNotNull();
        assertThat(preflight.getStatus()).isEqualTo(200);
        assertThat(preflightChain.getRequest()).isNotNull();
    }

    @Test
    void aTooShortSecretIsRejectedAtStartup() {
        assertThatThrownBy(() -> new JwtAuthFilter("short", ISSUER, INTERNAL_TOKEN))
                .isInstanceOf(IllegalStateException.class);
    }

    // ------------------------------------------------------------------ internal token (2026-11-15)

    @Test
    void everyForwardedRequestCarriesTheInternalToken() throws Exception {
        MockHttpServletRequest anonymousRead = new MockHttpServletRequest("GET", "/api/v1/posts");
        MockHttpServletRequest login = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        MockHttpServletRequest authenticated = new MockHttpServletRequest("POST", "/api/v1/posts");
        authenticated.addHeader("Authorization", "Bearer " + validToken());

        for (MockHttpServletRequest request : List.of(anonymousRead, login, authenticated)) {
            MockFilterChain chain = new MockFilterChain();
            run(request, chain);
            HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();
            assertThat(forwarded.getHeader("X-Internal-Token")).isEqualTo(INTERNAL_TOKEN);
            assertThat(java.util.Collections.list(forwarded.getHeaderNames())).contains("X-Internal-Token");
        }
    }

    @Test
    void anInternalTokenSentByTheClientIsReplaced() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/posts");
        request.addHeader("x-internal-token", "guessed");
        request.addHeader("X-User-Roles", "ADMIN");
        MockFilterChain chain = new MockFilterChain();

        run(request, chain);

        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();
        assertThat(java.util.Collections.list(forwarded.getHeaders("X-Internal-Token"))).containsExactly(INTERNAL_TOKEN);
        assertThat(java.util.Collections.list(forwarded.getHeaderNames()))
                .filteredOn(name -> name.equalsIgnoreCase("x-internal-token")).hasSize(1);
        assertThat(forwarded.getHeader("X-User-Roles")).isNull();
    }

    @Test
    void aBlankInternalTokenIsRefusedAtStartup() {
        assertThatThrownBy(() -> new JwtAuthFilter(SECRET, ISSUER, " "))
                .isInstanceOf(IllegalStateException.class);
    }

    // ------------------------------------------------------------------ keycloak RS256 mode (Phase 13)

    private static final String KEYCLOAK_ISSUER = "http://localhost:8180/realms/tounsiguide";

    private static KeyPair generateRsaKeyPair() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        return gen.generateKeyPair();
    }

    private static JwtAuthFilter keycloakFilter(RSAPublicKey publicKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(KEYCLOAK_ISSUER));
        return new JwtAuthFilter(decoder, INTERNAL_TOKEN);
    }

    private static String rsaToken(RSAPrivateKey privateKey, String issuer, Instant expiresAt) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer)
                .subject("50635ef7-455a-5063-9184-6671eea557bc")
                .claim("name", "Admin TounsiGuide")
                .claim("roles", List.of("ADMIN", "MEMBER"))
                .issueTime(new Date())
                .expirationTime(Date.from(expiresAt))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        jwt.sign(new RSASSASigner(privateKey));
        return jwt.serialize();
    }

    @Test
    void keycloakValidRs256TokenMapsSubAndRolesToDownstreamHeaders() throws Exception {
        KeyPair kp = generateRsaKeyPair();
        JwtAuthFilter kcFilter = keycloakFilter((RSAPublicKey) kp.getPublic());
        String jwt = rsaToken((RSAPrivateKey) kp.getPrivate(), KEYCLOAK_ISSUER, Instant.now().plusSeconds(600));

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + jwt);
        request.addHeader("X-User-Id", "spoofed");
        request.addHeader("X-User-Roles", "FAKE");
        MockFilterChain chain = new MockFilterChain();
        MockHttpServletResponse response = new MockHttpServletResponse();

        kcFilter.doFilter(request, response, chain);

        assertThat(response.getStatus()).isEqualTo(200);
        HttpServletRequest forwarded = (HttpServletRequest) chain.getRequest();
        assertThat(forwarded.getHeader("X-User-Id")).isEqualTo("50635ef7-455a-5063-9184-6671eea557bc");
        assertThat(forwarded.getHeader("X-User-Roles")).isEqualTo("ADMIN,MEMBER");
        assertThat(URLDecoder.decode(forwarded.getHeader("X-User-Name"), StandardCharsets.UTF_8))
                .isEqualTo("Admin TounsiGuide");
        assertThat(forwarded.getHeader("X-Internal-Token")).isEqualTo(INTERNAL_TOKEN);
    }

    @Test
    void keycloakExpiredTokenIsRejectedWith401() throws Exception {
        KeyPair kp = generateRsaKeyPair();
        JwtAuthFilter kcFilter = keycloakFilter((RSAPublicKey) kp.getPublic());
        String expired = rsaToken((RSAPrivateKey) kp.getPrivate(), KEYCLOAK_ISSUER, Instant.now().minusSeconds(60));

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + expired);
        MockHttpServletResponse response = new MockHttpServletResponse();

        kcFilter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("\"code\":\"UNAUTHORIZED\"");
    }

    @Test
    void keycloakTokenSignedWithWrongKeyIsRejectedWith401() throws Exception {
        KeyPair trusted = generateRsaKeyPair();
        KeyPair untrusted = generateRsaKeyPair();
        JwtAuthFilter kcFilter = keycloakFilter((RSAPublicKey) trusted.getPublic());
        String forged = rsaToken((RSAPrivateKey) untrusted.getPrivate(), KEYCLOAK_ISSUER, Instant.now().plusSeconds(600));

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + forged);
        MockHttpServletResponse response = new MockHttpServletResponse();

        kcFilter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void keycloakTokenWithWrongIssuerIsRejectedWith401() throws Exception {
        KeyPair kp = generateRsaKeyPair();
        JwtAuthFilter kcFilter = keycloakFilter((RSAPublicKey) kp.getPublic());
        String wrongIssuer = rsaToken((RSAPrivateKey) kp.getPrivate(), "https://evil.example/realms/other", Instant.now().plusSeconds(600));

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/posts");
        request.addHeader("Authorization", "Bearer " + wrongIssuer);
        MockHttpServletResponse response = new MockHttpServletResponse();

        kcFilter.doFilter(request, response, new MockFilterChain());

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void keycloakPublicReadPassesWithoutTokenAndWriteRequiresToken() throws Exception {
        KeyPair kp = generateRsaKeyPair();
        JwtAuthFilter kcFilter = keycloakFilter((RSAPublicKey) kp.getPublic());

        MockFilterChain readChain = new MockFilterChain();
        MockHttpServletResponse readResp = new MockHttpServletResponse();
        kcFilter.doFilter(new MockHttpServletRequest("GET", "/api/v1/posts"), readResp, readChain);
        assertThat(readResp.getStatus()).isEqualTo(200);
        assertThat(((HttpServletRequest) readChain.getRequest()).getHeader("X-User-Id")).isNull();

        MockHttpServletResponse writeResp = new MockHttpServletResponse();
        kcFilter.doFilter(new MockHttpServletRequest("POST", "/api/v1/posts"), writeResp, new MockFilterChain());
        assertThat(writeResp.getStatus()).isEqualTo(401);
    }
}
