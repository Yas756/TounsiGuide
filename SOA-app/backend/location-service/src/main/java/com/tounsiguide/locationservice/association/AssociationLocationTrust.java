package com.tounsiguide.locationservice.association;

import com.tounsiguide.locationservice.location.LocationTrust;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Trust of a Location = its best live association (Note 3). A Location needs verification when it has at least one
 * live association (not rejected, post not deleted) and none of them is trusted: every score is below
 * {@code tounsiguide.association.unresolved-threshold} and no administrator settled any of them. A Location no post
 * is linked to yet is not flagged (directory places are curated).
 */
@Component
public class AssociationLocationTrust implements LocationTrust {

    private final AssociationRepository repository;
    private final AssociationProperties properties;

    public AssociationLocationTrust(AssociationRepository repository, AssociationProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> unresolvedLocationIds(Collection<Long> locationIds) {
        List<Long> ids = locationIds == null ? List.of()
                : locationIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Set.of();
        }
        Set<Long> unresolved = new HashSet<>(repository.findLocationIdsWithLiveAssociations(ids));
        if (unresolved.isEmpty()) {
            return Set.of();
        }
        repository.findTrustedLocationIds(ids, properties.unresolvedThreshold()).forEach(unresolved::remove);
        return unresolved;
    }
}
