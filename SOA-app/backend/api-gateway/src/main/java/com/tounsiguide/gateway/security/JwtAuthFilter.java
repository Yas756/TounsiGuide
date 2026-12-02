package com.tounsiguide.gateway.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Validates the access token (HS256 JWT issued by the Identity Service) and tells the services behind the
 * Gateway who is calling, through X-User-Id, X-User-Name and X-User-Roles (see AUTH_CONTRACT.md).
 *
 * <ul>
 *   <li>Any X-User-* or X-Internal-Token header sent by the client is removed first, so nobody can pretend to be
 *       someone else.</li>
 *   <li>Every forwarded request carries X-Internal-Token (shared secret {@code tounsiguide.security.internal-token}):
 *       the services refuse any request without it, so they can only be reached through the Gateway.</li>
 *   <li>/api/v1/auth/**, CORS preflight and /actuator/** need no token.</li>
 *   <li>Reading (GET/HEAD on /api/v1/**) is public, except account data (/api/v1/users/**, /api/v1/admin/**).
 *       /api/v1/users/public (names and pictures only) is public too.
 *       A token that is sent must still be valid.</li>
 *   <li>Everything else needs a valid token, otherwise the answer is 401.</li>
 * </ul>
 * The services still decide what the user may do (author only, admin only...).
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter implements Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_NAME_HEADER = "X-User-Name";
    public static final String USER_ROLES_HEADER = "X-User-Roles";

    public static final String INTERNAL_TOKEN_HEADER = "X-Internal-Token";

    private static final String USER_HEADER_PREFIX = "x-user-";
    private static final String INTERNAL_TOKEN_LOWER = "x-internal-token";

    private final String mode;
    private final byte[] secret;
    private final String issuer;
    private final String internalToken;
    private final JwtDecoder keycloakJwtDecoder;

    /** Legacy (HS256) constructor kept for existing unit tests. */
    public JwtAuthFilter(String secret, String issuer, String internalToken) {
        this("legacy", secret, issuer, internalToken, null);
    }

    /** Keycloak (RS256) constructor for unit tests with an in-memory RSA public key decoder. */
    JwtAuthFilter(JwtDecoder keycloakJwtDecoder, String internalToken) {
        this("keycloak", "", "", internalToken, keycloakJwtDecoder);
    }

    @Autowired
    public JwtAuthFilter(
            @Value("${tounsiguide.security.mode:legacy}") String mode,
            @Value("${tounsiguide.security.jwt.secret}") String secret,
            @Value("${tounsiguide.security.jwt.issuer:tounsiguide-identity}") String issuer,
            @Value("${tounsiguide.security.internal-token}") String internalToken,
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:http://localhost:8180/realms/tounsiguide}") String keycloakIssuer,
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri:http://localhost:8180/realms/tounsiguide/protocol/openid-connect/certs}") String keycloakJwkSetUri
    ) {
        this(
                mode,
                secret,
                issuer,
                internalToken,
                "keycloak".equalsIgnoreCase(mode) ? buildKeycloakDecoder(keycloakIssuer, keycloakJwkSetUri) : null
        );
    }

    private JwtAuthFilter(
            String mode,
            String secret,
            String issuer,
            String internalToken,
            JwtDecoder keycloakJwtDecoder
    ) {
        if (internalToken == null || internalToken.isBlank()) {
            throw new IllegalStateException("tounsiguide.security.internal-token must be set");
        }
        this.mode = mode == null ? "legacy" : mode.trim().toLowerCase(Locale.ROOT);
        if (!"legacy".equals(this.mode) && !"keycloak".equals(this.mode)) {
            throw new IllegalStateException("tounsiguide.security.mode must be 'legacy' or 'keycloak'");
        }
        if ("legacy".equals(this.mode)) {
            this.secret = secret.getBytes(StandardCharsets.UTF_8);
            if (this.secret.length < 32) {
                throw new IllegalStateException("tounsiguide.security.jwt.secret must be at least 32 characters");
            }
            this.keycloakJwtDecoder = null;
        } else {
            this.secret = new byte[0];
            if (keycloakJwtDecoder == null) {
                throw new IllegalStateException("Keycloak JwtDecoder must be configured when mode=keycloak");
            }
            this.keycloakJwtDecoder = keycloakJwtDecoder;
        }
        this.issuer = issuer;
        this.internalToken = internalToken;
    }

    private static JwtDecoder buildKeycloakDecoder(String issuerUri, String jwkSetUri) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuerUri));
        return decoder;
    }

    /** The headers the Gateway adds: the caller's identity (if any) and the internal token. */
    private Map<String, String> trusted(Map<String, String> identity) {
        Map<String, String> headers = new LinkedHashMap<>(identity);
        headers.put(INTERNAL_TOKEN_HEADER, internalToken);
        return headers;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {
        String method = request.getMethod();
        String path = request.getRequestURI();

        if ("OPTIONS".equalsIgnoreCase(method) || path.startsWith("/api/v1/auth/") || path.startsWith("/actuator")) {
            chain.doFilter(new UserHeadersRequest(request, trusted(Map.of())), response);
            return;
        }

        String token = bearerToken(request);
        if (token == null) {
            if (isPublicRead(method, path)) {
                chain.doFilter(new UserHeadersRequest(request, trusted(Map.of())), response);
            } else {
                unauthorized(request, response, "Authentication is required");
            }
            return;
        }

        Map<String, String> identity;
        try {
            identity = verify(token);
        } catch (InvalidTokenException exception) {
            unauthorized(request, response, exception.getMessage());
            return;
        }
        chain.doFilter(new UserHeadersRequest(request, trusted(identity)), response);
    }

    private static String bearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return null;
        }
        String token = header.substring(7).trim();
        return token.isEmpty() ? null : token;
    }

    /** Public names and profile pictures (no e-mail, no roles), shown next to posts even to visitors. */
    static final String PUBLIC_PROFILES_PATH = "/api/v1/users/public";

    private static boolean isPublicRead(String method, String path) {
        boolean safeMethod = "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method);
        if (safeMethod && PUBLIC_PROFILES_PATH.equals(path)) {
            return true;
        }
        // Account data is never public, even for reading.
        boolean accountData = path.startsWith("/api/v1/users/") || path.startsWith("/api/v1/admin/");
        return safeMethod && path.startsWith("/api/v1/") && !accountData;
    }

    private Map<String, String> verify(String token) {
        if ("keycloak".equals(mode)) {
            return verifyKeycloak(token);
        }
        return verifyLegacy(token);
    }

    private Map<String, String> verifyKeycloak(String token) {
        try {
            Jwt jwt = keycloakJwtDecoder.decode(token);
            String subject = jwt.getSubject();
            if (subject == null || subject.isBlank()) {
                throw new InvalidTokenException("Invalid token");
            }
            List<String> roles = jwt.getClaimAsStringList("roles");
            String name = jwt.getClaimAsString("name");
            return buildIdentityHeaders(subject, roles, name);
        } catch (JwtException exception) {
            String msg = exception.getMessage();
            if (msg != null && msg.toLowerCase(Locale.ROOT).contains("expired")) {
                throw new InvalidTokenException("Token expired");
            }
            throw new InvalidTokenException("Invalid token");
        }
    }

    private Map<String, String> verifyLegacy(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(secret))) {
                throw new InvalidTokenException("Invalid token");
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            if (!issuer.equals(claims.getIssuer())) {
                throw new InvalidTokenException("Invalid token");
            }
            Date expiration = claims.getExpirationTime();
            if (expiration == null || !expiration.toInstant().isAfter(Instant.now())) {
                throw new InvalidTokenException("Token expired");
            }
            String subject = claims.getSubject();
            if (subject == null || subject.isBlank()) {
                throw new InvalidTokenException("Invalid token");
            }

            List<String> roles = claims.getStringListClaim("roles");
            String name = claims.getStringClaim("name");
            return buildIdentityHeaders(subject, roles, name);
        } catch (ParseException | JOSEException exception) {
            throw new InvalidTokenException("Invalid token");
        }
    }

    private static Map<String, String> buildIdentityHeaders(String subject, List<String> roles, String name) {
        Map<String, String> identity = new LinkedHashMap<>();
        identity.put(USER_ID_HEADER, subject);
        identity.put(USER_ROLES_HEADER, roles == null ? "" : String.join(",", roles));
        if (name != null && !name.isBlank()) {
            // Names can hold accents or Arabic letters, which are not safe in a raw HTTP header.
            identity.put(USER_NAME_HEADER, URLEncoder.encode(name, StandardCharsets.UTF_8));
        }
        return identity;
    }

    private static void unauthorized(
            HttpServletRequest request,
            HttpServletResponse response,
            String message
    ) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setHeader("WWW-Authenticate", "Bearer");
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"timestamp\":\"" + Instant.now()
                + "\",\"status\":401,\"code\":\"UNAUTHORIZED\",\"message\":\"" + json(message)
                + "\",\"path\":\"" + json(request.getRequestURI()) + "\",\"details\":{}}");
    }

    private static String json(String value) {
        StringBuilder out = new StringBuilder();
        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                default -> out.append(c < 0x20 ? ' ' : c);
            }
        }
        return out.toString();
    }

    private static final class InvalidTokenException extends RuntimeException {
        InvalidTokenException(String message) {
            super(message);
        }
    }

    /** The request as the services will see it: client X-User-* headers removed, trusted ones added. */
    private static final class UserHeadersRequest extends HttpServletRequestWrapper {

        private final Map<String, String> userHeaders = new LinkedHashMap<>();

        UserHeadersRequest(HttpServletRequest request, Map<String, String> identity) {
            super(request);
            identity.forEach((name, value) -> userHeaders.put(name.toLowerCase(Locale.ROOT), value));
        }

        private static boolean isUserHeader(String name) {
            if (name == null) {
                return false;
            }
            String lower = name.toLowerCase(Locale.ROOT);
            return lower.startsWith(USER_HEADER_PREFIX) || lower.equals(INTERNAL_TOKEN_LOWER);
        }

        @Override
        public String getHeader(String name) {
            if (isUserHeader(name)) {
                return userHeaders.get(name.toLowerCase(Locale.ROOT));
            }
            return super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (isUserHeader(name)) {
                String value = userHeaders.get(name.toLowerCase(Locale.ROOT));
                return value == null ? Collections.emptyEnumeration() : Collections.enumeration(List.of(value));
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            Set<String> names = new LinkedHashSet<>();
            for (Enumeration<String> original = super.getHeaderNames(); original != null && original.hasMoreElements(); ) {
                String name = original.nextElement();
                if (!isUserHeader(name)) {
                    names.add(name);
                }
            }
            userHeaders.keySet().forEach(name -> names.add(canonical(name)));
            return Collections.enumeration(names);
        }

        private static String canonical(String lowerCaseName) {
            return switch (lowerCaseName) {
                case "x-user-id" -> USER_ID_HEADER;
                case "x-user-name" -> USER_NAME_HEADER;
                case "x-user-roles" -> USER_ROLES_HEADER;
                case INTERNAL_TOKEN_LOWER -> INTERNAL_TOKEN_HEADER;
                default -> lowerCaseName;
            };
        }
    }
}
