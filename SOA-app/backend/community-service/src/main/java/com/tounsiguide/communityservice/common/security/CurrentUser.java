package com.tounsiguide.communityservice.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Identity of the caller, read from the headers the Gateway adds after it has validated the JWT
 * (see AUTH_CONTRACT.md). This service is never exposed directly: only the Gateway may reach it.
 */
public record CurrentUser(String id, String displayName, Set<String> roles) {

    public static final String ID_HEADER = "X-User-Id";
    public static final String NAME_HEADER = "X-User-Name";
    public static final String ROLES_HEADER = "X-User-Roles";

    private static final String ADMIN = "ADMIN";
    private static final String DEFAULT_NAME = "Membre";

    /**
     * @param id          value of X-User-Id (the user's UUID)
     * @param encodedName value of X-User-Name, URL-encoded UTF-8 (names can contain accents or Arabic)
     * @param roles       value of X-User-Roles, comma separated
     * @throws UnauthorizedException when there is no user id
     */
    public static CurrentUser fromHeaders(String id, String encodedName, String roles) {
        if (id == null || id.isBlank()) {
            throw new UnauthorizedException("Authentication is required");
        }
        String name = DEFAULT_NAME;
        if (encodedName != null && !encodedName.isBlank()) {
            name = URLDecoder.decode(encodedName, StandardCharsets.UTF_8);
        }
        Set<String> roleSet = roles == null ? Set.of() : Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        return new CurrentUser(id.trim(), name, roleSet);
    }

    /** Reads the authenticated user from a validated OAuth2 {@link Jwt} token. */
    public static CurrentUser fromJwt(Jwt jwt) {
        String id = jwt.getSubject();
        if (id == null || id.isBlank()) {
            throw new UnauthorizedException("Authentication is required");
        }
        String name = jwt.getClaimAsString("name");
        if (name == null || name.isBlank()) {
            name = DEFAULT_NAME;
        }
        List<String> claimRoles = jwt.getClaimAsStringList("roles");
        Set<String> roleSet = claimRoles == null ? Set.of() : claimRoles.stream()
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        return new CurrentUser(id.trim(), name, roleSet);
    }

    public boolean isAdmin() {
        return roles.contains(ADMIN);
    }

    /**
     * For public reads, where the caller may be anonymous: checks Spring Security context first (JWT mode),
     * then falls back to X-User-Roles header (legacy mode).
     */
    public static boolean isAdminFromContextOrHeader(String roles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> ("ROLE_" + ADMIN).equals(a.getAuthority()))) {
            return true;
        }
        return isAdminRoles(roles);
    }

    /** Returns the user's subject from JWT when present, otherwise the X-User-Id header (may be null). */
    public static String userIdFromContextOrHeader(String headerUserId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            return jwtAuth.getToken().getSubject();
        }
        return headerUserId;
    }

    /**
     * For public reads, where the caller may be anonymous: true when the X-User-Roles value set by the Gateway
     * contains ADMIN. The Gateway removes any X-User-* header sent by a client, so this cannot be faked.
     */
    public static boolean isAdminRoles(String roles) {
        return roles != null && Arrays.stream(roles.split(",")).map(String::trim).anyMatch(ADMIN::equals);
    }

    public boolean isAuthor(String authorId) {
        return id.equals(authorId);
    }

    /** Only the author may edit. */
    public void requireAuthor(String authorId) {
        if (!isAuthor(authorId)) {
            throw new ForbiddenException("Only the author can modify this content");
        }
    }

    /** The author or an administrator may delete. */
    public void requireAuthorOrAdmin(String authorId) {
        if (!isAuthor(authorId) && !isAdmin()) {
            throw new ForbiddenException("Only the author or an administrator can delete this content");
        }
    }
}
