package com.tounsiguide.identity.keycloak;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;

/**
 * Feign client for the Keycloak Admin REST API using the {@code tounsiguide-backend}
 * confidential service account (with Resilience4j circuit breaker via Spring Cloud OpenFeign).
 */
@FeignClient(name = "keycloak-admin", url = "${tounsiguide.keycloak.url:http://localhost:8180}")
public interface KeycloakAdminFeignClient {

    @PostMapping(value = "/realms/{realm}/protocol/openid-connect/token",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    KeycloakTokenResponse getServiceToken(@PathVariable("realm") String realm,
                                          @RequestBody String formBody);

    @GetMapping("/admin/realms/{realm}/users/{userId}/role-mappings/realm/available")
    List<KeycloakRole> getAvailableUserRealmRoles(@PathVariable("realm") String realm,
                                                  @PathVariable("userId") String userId,
                                                  @RequestHeader("Authorization") String bearerToken);

    @GetMapping("/admin/realms/{realm}/users/{userId}/role-mappings/realm")
    List<KeycloakRole> getUserRealmRoles(@PathVariable("realm") String realm,
                                         @PathVariable("userId") String userId,
                                         @RequestHeader("Authorization") String bearerToken);

    @PostMapping("/admin/realms/{realm}/users/{userId}/role-mappings/realm")
    void addUserRealmRoles(@PathVariable("realm") String realm,
                           @PathVariable("userId") String userId,
                           @RequestHeader("Authorization") String bearerToken,
                           @RequestBody List<KeycloakRole> roles);

    @DeleteMapping("/admin/realms/{realm}/users/{userId}/role-mappings/realm")
    void removeUserRealmRoles(@PathVariable("realm") String realm,
                              @PathVariable("userId") String userId,
                              @RequestHeader("Authorization") String bearerToken,
                              @RequestBody List<KeycloakRole> roles);
}
