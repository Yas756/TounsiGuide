package com.tounsiguide.locationservice.matching.analysis;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Remote {@link AssociationAnalyzer} delegating to the Python FastAPI {@code matching-service}
 * via OpenFeign + Resilience4j circuit breaker. Enabled when {@code tounsiguide.analysis.provider=remote}.
 * Failures or timeouts are caught by {@link GuardedAssociationAnalyzer}, which falls back to {@code rule-based}.
 */
@Component
@ConditionalOnProperty(name = "tounsiguide.analysis.provider", havingValue = "remote")
public class RemoteAssociationAnalyzer implements AssociationAnalyzer {

    public static final String NAME = "remote";

    private final MatchingFeignClient client;

    public RemoteAssociationAnalyzer(MatchingFeignClient client) {
        this.client = client;
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public AnalysisResult analyse(AnalysisContext context) {
        return client.analyze(context);
    }
}
