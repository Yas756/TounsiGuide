package com.tounsiguide.identity.controller;

import com.tounsiguide.identity.config.SecurityProperties;
import com.tounsiguide.identity.dto.AuthResponse;
import com.tounsiguide.identity.dto.LoginRequest;
import com.tounsiguide.identity.dto.RefreshRequest;
import com.tounsiguide.identity.dto.RegisterRequest;
import com.tounsiguide.identity.exception.ApiException;
import com.tounsiguide.identity.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final SecurityProperties securityProperties;
    private final String issuerUri;

    public AuthController(AuthService authService,
                          SecurityProperties securityProperties,
                          @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:http://localhost:8180/realms/tounsiguide}") String issuerUri) {
        this.authService = authService;
        this.securityProperties = securityProperties;
        this.issuerUri = issuerUri;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        rejectIfKeycloakMode();
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        rejectIfKeycloakMode();
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        rejectIfKeycloakMode();
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request) {
        rejectIfKeycloakMode();
        authService.logout(request);
    }

    private void rejectIfKeycloakMode() {
        if (securityProperties.isKeycloakMode()) {
            throw ApiException.gone("Authentification gérée par Keycloak : " + issuerUri + "/protocol/openid-connect/auth");
        }
    }
}
