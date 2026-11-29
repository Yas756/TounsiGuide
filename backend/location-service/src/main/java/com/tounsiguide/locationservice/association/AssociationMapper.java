package com.tounsiguide.locationservice.association;

import com.tounsiguide.locationservice.association.dto.AssociationResponse;
import com.tounsiguide.locationservice.association.dto.DecisionResponse;
import com.tounsiguide.locationservice.location.Location;
import com.tounsiguide.locationservice.matching.analysis.AnalysisResult;
import com.tounsiguide.locationservice.matching.analysis.LocationVerdict;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Entities to API responses, and the analysis to and from its stored JSON. */
@Component
public class AssociationMapper {

    private static final Logger log = LoggerFactory.getLogger(AssociationMapper.class);
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {
    };

    private final JsonMapper jsonMapper;
    private final AssociationProperties properties;

    public AssociationMapper(JsonMapper jsonMapper, AssociationProperties properties) {
        this.jsonMapper = jsonMapper;
        this.properties = properties;
    }

    /** Full view with the trust metrics: for administrators only. */
    public AssociationResponse toResponse(Association association) {
        return toResponse(association, false);
    }

    /**
     * Public and member view (Note 2): no score, no analysis scores, no evidence weights. Only
     * {@code needsVerification} tells that the place is not trusted enough yet.
     */
    public AssociationResponse toPublicResponse(Association association) {
        Location location = association.getLocation();
        return new AssociationResponse(
                association.getId(),
                association.getPostId(),
                new AssociationResponse.LocationRef(location.getId(), location.getName(), location.getCity()),
                association.getOrigin(),
                association.getStatus(),
                null,
                association.isForced(),
                null,
                association.getEvidence().stream().map(e -> toEvidence(e, false)).toList(),
                association.getCreatedBy(),
                association.getCreatedAt(),
                association.getDecidedBy(),
                association.getDecidedAt(),
                association.getDecisionReason(),
                association.isPostDeleted(),
                association.getPostDeletedAt(),
                null,
                needsVerification(association)
        );
    }

    /** Full view, or the public one when {@code full} is false. */
    public AssociationResponse toResponse(Association association, boolean full, boolean withHistory) {
        return full ? toResponse(association, withHistory) : toPublicResponse(association);
    }

    /**
     * Note 3: a place whose score is below the unresolved threshold is shown as "Unresolved · Needs verification",
     * unless an administrator settled it. Rejected associations are never flagged.
     */
    public boolean needsVerification(Association association) {
        return association.getStatus() != Status.REJECTED
                && !association.isVerifiedByAdmin()
                && properties.belowUnresolvedThreshold(association.getScore());
    }

    /** With {@code withHistory}, the decision history is included (single association view). Administrators only. */
    public AssociationResponse toResponse(Association association, boolean withHistory) {
        Location location = association.getLocation();
        return new AssociationResponse(
                association.getId(),
                association.getPostId(),
                new AssociationResponse.LocationRef(location.getId(), location.getName(), location.getCity()),
                association.getOrigin(),
                association.getStatus(),
                association.getScore(),
                association.isForced(),
                readAnalysis(association.getAnalysis()),
                association.getEvidence().stream().map(e -> toEvidence(e, true)).toList(),
                association.getCreatedBy(),
                association.getCreatedAt(),
                association.getDecidedBy(),
                association.getDecidedAt(),
                association.getDecisionReason(),
                association.isPostDeleted(),
                association.getPostDeletedAt(),
                withHistory ? toHistory(association) : null,
                needsVerification(association)
        );
    }

    public List<DecisionResponse> toHistory(Association association) {
        return association.getDecisions().stream()
                .map(d -> new DecisionResponse(d.getId(), d.getFromStatus(), d.getToStatus(), d.getActorId(),
                        d.getActorRole(), d.getReason(), d.getCreatedAt()))
                .toList();
    }

    private static AssociationResponse.EvidenceResponse toEvidence(AssociationEvidence evidence, boolean withWeight) {
        return new AssociationResponse.EvidenceResponse(evidence.getId(), evidence.getType(), evidence.getDirection(),
                withWeight ? Integer.valueOf(evidence.getWeight()) : null, evidence.getActorId(), evidence.getActorName(), evidence.getCommentId(),
                evidence.getNote(), evidence.getCreatedAt());
    }

    /** JSON stored on the association: provider, version, scores, reasoning, mentions, date (section 5.1). */
    public String analysisJson(AnalysisResult result, LocationVerdict verdict, Instant analysedAt) {
        Map<String, Object> analysis = new LinkedHashMap<>();
        analysis.put("provider", result.provider());
        analysis.put("providerVersion", result.providerVersion());
        analysis.put("supportScore", verdict.supportScore());
        analysis.put("opposeScore", verdict.opposeScore());
        analysis.put("reasoning", verdict.reasoning());
        analysis.put("overallReasoning", result.reasoning());
        analysis.put("mentions", verdict.mentions().stream().map(m -> {
            Map<String, Object> mention = new LinkedHashMap<>();
            mention.put("text", m.text());
            mention.put("commentId", m.commentId());
            mention.put("type", m.type().name());
            return mention;
        }).toList());
        analysis.put("analysedAt", analysedAt.toString());
        return jsonMapper.writeValueAsString(analysis);
    }

    private Map<String, Object> readAnalysis(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return jsonMapper.readValue(json, MAP);
        } catch (JacksonException exception) {
            log.warn("Unreadable stored analysis: {}", exception.getMessage());
            return null;
        }
    }
}
