package com.tounsiguide.locationservice.location;

import java.util.Collection;
import java.util.Set;

/**
 * Which Locations must be shown as "Unresolved · Needs verification" (Note 3). Implemented from the associations
 * (their trust score); kept as an interface so the Location package does not depend on how trust is computed.
 */
@FunctionalInterface
public interface LocationTrust {

    /** Nobody needs verification (tests, or no associations at all). */
    LocationTrust NONE = ids -> Set.of();

    /** The ids among {@code locationIds} that need verification. */
    Set<Long> unresolvedLocationIds(Collection<Long> locationIds);
}
