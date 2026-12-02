package com.tounsiguide.businessservice.client.feign;

import com.tounsiguide.businessservice.common.error.ConflictException;
import com.tounsiguide.businessservice.common.error.DependencyUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;

/**
 * Maps Feign HTTP errors to the existing business-service exceptions so that callers
 * see the same behaviour as before the OpenFeign migration.
 *
 * <p>404 and 409 are handled per-method in the client wrappers (they depend on context).
 * This decoder only catches "everything else" and turns it into the appropriate
 * {@link DependencyUnavailableException}.</p>
 */
public class FeignErrorDecoder implements ErrorDecoder {

    private final String serviceCode;
    private final String message;

    public FeignErrorDecoder(String serviceCode, String message) {
        this.serviceCode = serviceCode;
        this.message = message;
    }

    @Override
    public Exception decode(String methodKey, Response response) {
        return new DependencyUnavailableException(serviceCode, message,
                new RuntimeException("HTTP " + response.status() + " from " + methodKey));
    }
}
