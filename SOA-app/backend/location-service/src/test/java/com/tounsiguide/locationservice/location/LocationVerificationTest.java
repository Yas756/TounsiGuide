package com.tounsiguide.locationservice.location;

import com.tounsiguide.locationservice.association.AssociationLocationTrust;
import com.tounsiguide.locationservice.association.AssociationProperties;
import com.tounsiguide.locationservice.association.AssociationRepository;
import com.tounsiguide.locationservice.geocoding.GeocodingProvider;
import com.tounsiguide.locationservice.location.dto.LocationResponse;
import com.tounsiguide.locationservice.matching.RuleBasedMatchingProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Note 3: Locations are flagged "Unresolved · Needs verification" from their associations, never with a number. */
@ExtendWith(MockitoExtension.class)
class LocationVerificationTest {

    @Mock
    private LocationRepository repository;
    @Mock
    private GeocodingProvider geocoder;
    @Mock
    private AssociationRepository associationRepository;

    private static Location location(long id, String name) {
        Location location = new Location(name, "Tunis", null, 36.8, 10.18, "cafe", LocationSource.DIRECTORY, null, "seed");
        ReflectionTestUtils.setField(location, "id", id);
        return location;
    }

    @Test
    void responsesCarryTheFlagFromTheTrust() {
        LocationService service = new LocationService(repository, new LocationMapper(), new RuleBasedMatchingProvider(),
                geocoder, ids -> Set.of(2L));
        when(repository.findByIdIn(List.of(1L, 2L))).thenReturn(List.of(location(2L, "B"), location(1L, "A")));
        when(repository.findWithAliasesById(2L)).thenReturn(Optional.of(location(2L, "B")));

        List<LocationResponse> found = service.getByIds(List.of(1L, 2L));

        assertThat(found).extracting(LocationResponse::id).containsExactly(1L, 2L);
        assertThat(found).extracting(LocationResponse::needsVerification).containsExactly(false, true);
        assertThat(service.getById(2L).needsVerification()).isTrue();
    }

    @Test
    void aLocationIsUnresolvedOnlyWhenItHasLiveAssociationsAndNoneIsTrusted() {
        AssociationLocationTrust trust = new AssociationLocationTrust(associationRepository, AssociationProperties.defaults());
        // 1: trusted association; 2: only low ones; 3: no association at all (not flagged).
        when(associationRepository.findLocationIdsWithLiveAssociations(anyCollection())).thenReturn(List.of(1L, 2L));
        when(associationRepository.findTrustedLocationIds(anyCollection(), eq(50))).thenReturn(List.of(1L));

        assertThat(trust.unresolvedLocationIds(List.of(1L, 2L, 3L))).containsExactly(2L);
    }

    @Test
    void theConfiguredThresholdIsUsed() {
        AssociationProperties strict = new AssociationProperties(null, null, null, null, 70);
        AssociationLocationTrust trust = new AssociationLocationTrust(associationRepository, strict);
        when(associationRepository.findLocationIdsWithLiveAssociations(anyCollection())).thenReturn(List.of(4L));
        when(associationRepository.findTrustedLocationIds(anyCollection(), eq(70))).thenReturn(List.of());

        assertThat(trust.unresolvedLocationIds(List.of(4L))).containsExactly(4L);
    }

    @Test
    void noIdsMeansNoQuery() {
        AssociationLocationTrust trust = new AssociationLocationTrust(associationRepository, AssociationProperties.defaults());

        assertThat(trust.unresolvedLocationIds(List.of())).isEmpty();
        verifyNoInteractions(associationRepository);
    }
}
