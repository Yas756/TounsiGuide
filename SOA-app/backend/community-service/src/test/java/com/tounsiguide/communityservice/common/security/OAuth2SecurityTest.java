package com.tounsiguide.communityservice.common.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OAuth2SecurityTest {

    private static final String INTERNAL_TOKEN = "dev-only-internal-token-change-me";

    @Autowired
    private MockMvc mvc;

    @Test
    void publicPostsAndModulesArePermittedWithoutUserToken() throws Exception {
        mvc.perform(get("/api/v1/posts").header(InternalTokenFilter.HEADER, INTERNAL_TOKEN))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/modules").header(InternalTokenFilter.HEADER, INTERNAL_TOKEN))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedPostCreationReturns401() throws Exception {
        mvc.perform(post("/api/v1/posts")
                        .header(InternalTokenFilter.HEADER, INTERNAL_TOKEN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void adminReportQueueRejectsMemberWith403AndAllowsAdminWithJwt() throws Exception {
        mvc.perform(get("/api/v1/reports/queue")
                        .header(InternalTokenFilter.HEADER, INTERNAL_TOKEN)
                        .with(jwt().jwt(j -> j.subject("member-1").claim("roles", List.of("MEMBER")))
                                .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mvc.perform(get("/api/v1/reports/queue")
                        .header(InternalTokenFilter.HEADER, INTERNAL_TOKEN)
                        .with(jwt().jwt(j -> j.subject("admin-1").claim("roles", List.of("ADMIN")))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test
    void adminModuleQueueRejectsMemberWith403AndAllowsAdminWithJwt() throws Exception {
        mvc.perform(get("/api/v1/modules/queue")
                        .header(InternalTokenFilter.HEADER, INTERNAL_TOKEN)
                        .with(jwt().jwt(j -> j.subject("member-1").claim("roles", List.of("MEMBER")))
                                .authorities(new SimpleGrantedAuthority("ROLE_MEMBER"))))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/v1/modules/queue")
                        .header(InternalTokenFilter.HEADER, INTERNAL_TOKEN)
                        .with(jwt().jwt(j -> j.subject("admin-1").claim("roles", List.of("ADMIN")))
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk());
    }

    @Test
    void operationalActuatorEndpointsNeedOnlyTheInternalToken() throws Exception {
        // Used by the SOA demo (circuit breaker states, config refresh) from inside the Docker network.
        mvc.perform(get("/actuator/circuitbreakers").header(InternalTokenFilter.HEADER, INTERNAL_TOKEN))
                .andExpect(status().isOk());

        mvc.perform(get("/actuator/circuitbreakers"))
                .andExpect(status().isUnauthorized());
    }
}
