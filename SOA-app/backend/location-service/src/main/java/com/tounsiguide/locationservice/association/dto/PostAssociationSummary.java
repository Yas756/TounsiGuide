package com.tounsiguide.locationservice.association.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Feed summary of one post: its confirmed place (or null) and how many proposals are open. */
public record PostAssociationSummary(Confirmed confirmed, int openProposals) {

    /**
     * @param score             only sent to an administrator (null, not serialized, for everyone else)
     * @param needsVerification the confirmed place scores below the unresolved threshold and no admin settled it
     */
    public record Confirmed(Long associationId, Long locationId,
                            @JsonInclude(JsonInclude.Include.NON_NULL) Integer score,
                            boolean needsVerification) {
    }
}
