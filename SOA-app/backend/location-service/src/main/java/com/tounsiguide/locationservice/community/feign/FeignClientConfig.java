package com.tounsiguide.locationservice.community.feign;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Shared Feign configuration: every outgoing call carries the internal token so the
 * downstream service's {@code InternalTokenFilter} lets it through.
 */
@Configuration
public class FeignClientConfig {

    @Bean
    public RequestInterceptor internalTokenInterceptor(
            @Value("${tounsiguide.security.internal-token}") String internalToken
    ) {
        return template -> template.header("X-Internal-Token", internalToken);
    }
}
