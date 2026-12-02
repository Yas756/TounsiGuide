package com.tounsiguide.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "tounsiguide.security")
public record SecurityProperties(String mode, Jwt jwt, BootstrapAdmin bootstrapAdmin) {

    public boolean isKeycloakMode() {
        return "keycloak".equalsIgnoreCase(mode);
    }

    public record Jwt(String secret, String issuer, Duration accessTokenTtl, Duration refreshTokenTtl) {
    }

    public record BootstrapAdmin(String email, String password) {
    }
}
