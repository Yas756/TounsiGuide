package com.tounsiguide.communityservice.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring Security OAuth2 resource-server configuration for Community Service.
 * Supports {@code tounsiguide.security.mode=keycloak} (RS256 JWT validation) and
 * {@code legacy} (Gateway-trusted {@code X-User-*} headers after {@link InternalTokenFilter}).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${tounsiguide.security.mode:legacy}") String mode
    ) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health", "/actuator/health/**", "/actuator/info", "/actuator/prometheus").permitAll()
                        // Other actuator endpoints (refresh, circuitbreakers, ...) are not user-facing: InternalTokenFilter
                        // already requires X-Internal-Token for them, and the gateway never routes /actuator/** publicly.
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/internal/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/posts",
                                "/api/v1/posts/*",
                                "/api/v1/posts/*/comments",
                                "/api/v1/posts/*/comments/*",
                                "/api/v1/posts/batch",
                                "/api/v1/posts/likes",
                                "/api/v1/posts/*/comments/likes",
                                "/api/v1/media/*",
                                "/api/v1/media/*/file"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/modules/mine").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/modules/queue").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/modules", "/api/v1/modules/*").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/v1/reports/queue",
                                "/api/v1/reports/restricted",
                                "/api/v1/reports/targets/*/*/history"
                        ).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/reports/targets/*/*/dismiss",
                                "/api/v1/reports/targets/*/*/restrict",
                                "/api/v1/reports/targets/*/*/restore",
                                "/api/v1/modules/*/approve",
                                "/api/v1/modules/*/reject",
                                "/api/v1/modules/*/archive",
                                "/api/v1/modules/admin",
                                "/api/v1/modules/*/restore"
                        ).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/modules/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/modules/*").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, e) -> writeError(req, res, 401, "UNAUTHORIZED", "Authentication is required"))
                        .accessDeniedHandler((req, res, e) -> writeError(req, res, 403, "FORBIDDEN", "Access denied"))
                );

        if ("keycloak".equalsIgnoreCase(mode)) {
            http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        } else {
            http.addFilterBefore(new GatewayHeaderAuthenticationFilter(), AnonymousAuthenticationFilter.class);
        }
        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<String> roles = jwt.getClaimAsStringList("roles");
            if (roles == null) {
                return List.of();
            }
            return roles.stream()
                    .map(String::trim)
                    .filter(r -> !r.isEmpty())
                    .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
        });
        return converter;
    }

    private static void writeError(HttpServletRequest req, HttpServletResponse res, int status, String code, String message)
            throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        res.getWriter().write("{\"timestamp\":\"" + Instant.now()
                + "\",\"status\":" + status + ",\"code\":\"" + code + "\",\"message\":\"" + message
                + "\",\"path\":\"" + req.getRequestURI().replace("\"", "\\\"") + "\",\"details\":{}}");
    }

    /** Populates SecurityContext from Gateway X-User-* headers in legacy mode when no JWT is already present. */
    private static final class GatewayHeaderAuthenticationFilter extends OncePerRequestFilter {
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                throws ServletException, IOException {
            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                String userId = request.getHeader(CurrentUser.ID_HEADER);
                if (userId != null && !userId.isBlank()) {
                    String rolesHeader = request.getHeader(CurrentUser.ROLES_HEADER);
                    Collection<GrantedAuthority> authorities = rolesHeader == null ? List.of() : Arrays.stream(rolesHeader.split(","))
                            .map(String::trim)
                            .filter(r -> !r.isEmpty())
                            .map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r))
                            .collect(Collectors.toList());
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(userId.trim(), null, authorities));
                }
            }
            chain.doFilter(request, response);
        }
    }
}
