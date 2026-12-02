package com.tounsiguide.identity;

import com.tounsiguide.identity.keycloak.KeycloakAdminFeignClient;
import com.tounsiguide.identity.keycloak.KeycloakRole;
import com.tounsiguide.identity.keycloak.KeycloakTokenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "tounsiguide.security.mode=keycloak",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/tounsiguide",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8180/realms/tounsiguide/protocol/openid-connect/certs"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KeycloakModeTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    KeycloakAdminFeignClient keycloakAdmin;

    @Value("${tounsiguide.security.internal-token}")
    String internalToken;

    @BeforeEach
    void setupKeycloakStub() {
        reset(keycloakAdmin);
        when(keycloakAdmin.getServiceToken(eq("tounsiguide"), anyString()))
                .thenReturn(new KeycloakTokenResponse("kc-service-token"));
        when(keycloakAdmin.getAvailableUserRealmRoles(eq("tounsiguide"), anyString(), anyString()))
                .thenReturn(List.of(
                        new KeycloakRole("role-biz-id", "BUSINESS_REP"),
                        new KeycloakRole("role-admin-id", "ADMIN")));
        when(keycloakAdmin.getUserRealmRoles(eq("tounsiguide"), anyString(), anyString()))
                .thenReturn(List.of(new KeycloakRole("role-member-id", "MEMBER")));
    }

    @Test
    void authEndpointsReturn410GoneInKeycloakMode() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"x@example.com\",\"displayName\":\"Xavier\",\"password\":\"Password123\"}"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.message", containsString("Keycloak")));

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"x@example.com\",\"password\":\"Password123\"}"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.message", containsString("Keycloak")));
    }

    @Test
    void meAutoProvisionsProfileFromKeycloakJwtOnFirstCall() throws Exception {
        String sub = UUID.randomUUID().toString();

        mvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(j -> j.subject(sub)
                                .claim("email", "Amine.KC@Example.com")
                                .claim("name", "Amine KC")
                                .claim("roles", List.of("MEMBER")))
                                .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sub))
                .andExpect(jsonPath("$.email").value("amine.kc@example.com"))
                .andExpect(jsonPath("$.displayName").value("Amine KC"))
                .andExpect(jsonPath("$.roles[0]").value("MEMBER"));

        // Second call returns the existing row cleanly
        mvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(j -> j.subject(sub)
                                .claim("email", "Amine.KC@Example.com")
                                .claim("name", "Amine KC")
                                .claim("roles", List.of("MEMBER")))
                                .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(sub));
    }

    @Test
    void grantBusinessRepSyncsToKeycloakAdminApi() throws Exception {
        String sub = UUID.randomUUID().toString();
        mvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(j -> j.subject(sub)
                                .claim("email", "rep.kc@example.com")
                                .claim("name", "Rep KC")
                                .claim("roles", List.of("MEMBER")))
                                .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isOk());

        mvc.perform(post("/internal/users/" + sub + "/roles/BUSINESS_REP")
                        .header("X-Internal-Token", internalToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[1]").value("BUSINESS_REP"));

        verify(keycloakAdmin, atLeastOnce()).addUserRealmRoles(
                eq("tounsiguide"),
                eq(sub),
                eq("Bearer kc-service-token"),
                eq(List.of(new KeycloakRole("role-biz-id", "BUSINESS_REP"))));
    }

    @Test
    void adminUpdateRolesSyncsToKeycloakAndRejectsNonAdmin() throws Exception {
        String sub = UUID.randomUUID().toString();
        mvc.perform(get("/api/v1/users/me")
                        .with(jwt().jwt(j -> j.subject(sub)
                                .claim("email", "target.kc@example.com")
                                .claim("name", "Target KC")
                                .claim("roles", List.of("MEMBER")))
                                .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isOk());

        mvc.perform(put("/api/v1/admin/users/" + sub + "/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roles\":[\"MEMBER\",\"ADMIN\"]}")
                        .with(jwt().jwt(j -> j.subject("member-1").claim("roles", List.of("MEMBER")))
                                .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/v1/admin/users/" + sub + "/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"roles\":[\"MEMBER\",\"ADMIN\"]}")
                        .with(jwt().jwt(j -> j.subject("admin-1").claim("roles", List.of("ADMIN")))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles.length()").value(2));

        verify(keycloakAdmin).addUserRealmRoles(
                eq("tounsiguide"),
                eq(sub),
                eq("Bearer kc-service-token"),
                any());
    }
}
