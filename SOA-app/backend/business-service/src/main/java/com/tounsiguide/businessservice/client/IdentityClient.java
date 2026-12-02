package com.tounsiguide.businessservice.client;

import com.tounsiguide.businessservice.client.feign.IdentityFeignClient;
import com.tounsiguide.businessservice.common.error.ConflictException;
import com.tounsiguide.businessservice.common.error.DependencyUnavailableException;
import feign.FeignException;
import org.springframework.stereotype.Component;

/**
 * Calls the Identity Service (8083) to give the global role BUSINESS_REP to a member whose page request was
 * approved (S3-B06). The role is added: the member keeps MEMBER and any other role. Being a member of a given
 * page is decided by this service (PageMember), never by the role alone.
 *
 * <p>Phase 6 – delegates to {@link IdentityFeignClient} (OpenFeign).</p>
 */
@Component
public class IdentityClient {

    private final IdentityFeignClient feignClient;

    public IdentityClient(IdentityFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    /**
     * Adds BUSINESS_REP to the user's roles (idempotent).
     *
     * @throws ConflictException              when the account no longer exists
     * @throws DependencyUnavailableException when the Identity Service cannot be reached or fails
     */
    public void grantBusinessRep(String userId) {
        try {
            feignClient.grantBusinessRep(userId);
        } catch (FeignException.NotFound exception) {
            throw new ConflictException("Le compte du demandeur n'existe plus");
        } catch (DependencyUnavailableException e) {
            throw e;
        } catch (Exception exception) {
            throw new DependencyUnavailableException("IDENTITY_SERVICE_UNAVAILABLE",
                    "Le service des comptes est temporairement indisponible", exception);
        }
    }
}
