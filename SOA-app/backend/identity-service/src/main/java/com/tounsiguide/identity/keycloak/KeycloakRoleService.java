package com.tounsiguide.identity.keycloak;

import com.tounsiguide.identity.config.SecurityProperties;
import com.tounsiguide.identity.domain.Role;
import com.tounsiguide.identity.exception.ApiException;
import feign.FeignException;
import org.springframework.cloud.client.circuitbreaker.NoFallbackAvailableException;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Synchronises realm role grants/updates to Keycloak when {@code tounsiguide.security.mode=keycloak}.
 * No-op in {@code legacy} mode.
 */
@Service
public class KeycloakRoleService {

    private final SecurityProperties securityProperties;
    private final KeycloakProperties keycloakProperties;
    private final KeycloakAdminFeignClient keycloakAdmin;

    public KeycloakRoleService(SecurityProperties securityProperties,
                               KeycloakProperties keycloakProperties,
                               KeycloakAdminFeignClient keycloakAdmin) {
        this.securityProperties = securityProperties;
        this.keycloakProperties = keycloakProperties;
        this.keycloakAdmin = keycloakAdmin;
    }

    public void assignRole(String userId, Role role) {
        if (!securityProperties.isKeycloakMode()) {
            return;
        }
        try {
            String bearer = serviceBearerToken();
            String realm = keycloakProperties.realm();
            List<KeycloakRole> available = keycloakAdmin.getAvailableUserRealmRoles(realm, userId, bearer);
            available.stream()
                    .filter(r -> role.name().equals(r.name()))
                    .findFirst()
                    .ifPresent(kcRole -> keycloakAdmin.addUserRealmRoles(realm, userId, bearer, List.of(kcRole)));
        } catch (FeignException.NotFound e) {
            throw ApiException.notFound("Utilisateur ou rôle introuvable dans Keycloak");
        } catch (NoFallbackAvailableException e) {
            if (e.getCause() instanceof FeignException.NotFound) {
                throw ApiException.notFound("Utilisateur ou rôle introuvable dans Keycloak");
            }
            throw ApiException.serviceUnavailable("Keycloak indisponible : " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
        } catch (FeignException e) {
            throw ApiException.serviceUnavailable("Keycloak indisponible : " + e.getMessage());
        }
    }

    public void syncRoles(String userId, Set<Role> targetRoles) {
        if (!securityProperties.isKeycloakMode()) {
            return;
        }
        try {
            String bearer = serviceBearerToken();
            String realm = keycloakProperties.realm();
            List<KeycloakRole> current = keycloakAdmin.getUserRealmRoles(realm, userId, bearer);
            List<KeycloakRole> available = keycloakAdmin.getAvailableUserRealmRoles(realm, userId, bearer);
            Set<String> currentNames = current.stream().map(KeycloakRole::name).collect(Collectors.toSet());
            Set<String> targetNames = targetRoles.stream().map(Role::name).collect(Collectors.toSet());
            Set<String> managedNames = Arrays.stream(Role.values()).map(Role::name).collect(Collectors.toSet());

            List<KeycloakRole> toAdd = available.stream()
                    .filter(r -> targetNames.contains(r.name()) && !currentNames.contains(r.name()))
                    .toList();
            if (!toAdd.isEmpty()) {
                keycloakAdmin.addUserRealmRoles(realm, userId, bearer, toAdd);
            }

            List<KeycloakRole> toRemove = current.stream()
                    .filter(r -> managedNames.contains(r.name()) && !targetNames.contains(r.name()))
                    .toList();
            if (!toRemove.isEmpty()) {
                keycloakAdmin.removeUserRealmRoles(realm, userId, bearer, toRemove);
            }
        } catch (FeignException.NotFound e) {
            throw ApiException.notFound("Utilisateur introuvable dans Keycloak");
        } catch (NoFallbackAvailableException e) {
            if (e.getCause() instanceof FeignException.NotFound) {
                throw ApiException.notFound("Utilisateur introuvable dans Keycloak");
            }
            throw ApiException.serviceUnavailable("Keycloak indisponible : " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
        } catch (FeignException e) {
            throw ApiException.serviceUnavailable("Keycloak indisponible : " + e.getMessage());
        }
    }

    private String serviceBearerToken() {
        String form = "grant_type=client_credentials"
                + "&client_id=" + encode(keycloakProperties.clientId())
                + "&client_secret=" + encode(keycloakProperties.clientSecret());
        KeycloakTokenResponse token = keycloakAdmin.getServiceToken(keycloakProperties.realm(), form);
        return "Bearer " + token.accessToken();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
