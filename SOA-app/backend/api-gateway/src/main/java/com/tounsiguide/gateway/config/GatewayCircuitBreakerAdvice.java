package com.tounsiguide.gateway.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;

/**
 * Translates {@link ResponseStatusException} raised by Gateway MVC's {@code CircuitBreaker} filter
 * when a downstream service is unreachable, timed out, or its circuit is open into the common
 * {@code 503 SERVICE_UNAVAILABLE} JSON body.
 */
@RestControllerAdvice
public class GatewayCircuitBreakerAdvice {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(ResponseStatusException ex,
                                                                    HttpServletRequest request) {
        if (ServiceUnavailableFilter.unreachable(ex) != null
                || ex.getStatusCode().value() == HttpStatus.GATEWAY_TIMEOUT.value()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "timestamp", Instant.now().toString(),
                            "status", 503,
                            "code", "SERVICE_UNAVAILABLE",
                            "message", "This part of TounsiGuide is temporarily unavailable. Try again in a moment.",
                            "path", request.getRequestURI(),
                            "details", Map.of()
                    ));
        }
        throw ex;
    }
}
