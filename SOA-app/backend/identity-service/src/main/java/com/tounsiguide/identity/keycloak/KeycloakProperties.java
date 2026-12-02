package com.tounsiguide.identity.keycloak;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tounsiguide.keycloak")
public record KeycloakProperties(String url, String realm, String clientId, String clientSecret) {
}
