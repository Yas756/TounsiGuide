package com.tounsiguide.locationservice.matching.analysis;

import com.sun.net.httpserver.HttpServer;
import com.tounsiguide.locationservice.association.AssociationProperties;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RemoteAssociationAnalyzerTest {

    @Test
    void returnsRemoteResultWhenMatchingServiceResponds() {
        AnalysisContext context = AssociationAnalyzerContractTest.disputedContext();
        long candidateId = context.candidateLocations().getFirst().id();
        MatchingFeignClient client = mock(MatchingFeignClient.class);
        AnalysisResult expected = new AnalysisResult(
                "remote",
                "matching-py-1.0",
                List.of(new LocationVerdict(candidateId, 85, 15, List.of(), "Python match")),
                "Analyse Python"
        );
        when(client.analyze(any())).thenReturn(expected);

        RemoteAssociationAnalyzer remote = new RemoteAssociationAnalyzer(client);
        GuardedAssociationAnalyzer guarded = new GuardedAssociationAnalyzer(
                List.of(remote, new RuleBasedAssociationAnalyzer(AssociationProperties.defaults())),
                new AnalysisProperties("remote", Duration.ofSeconds(5), "rule-based")
        );

        AnalysisResult actual = guarded.analyse(context);
        assertThat(actual.provider()).isEqualTo("remote");
        assertThat(actual.providerVersion()).isEqualTo("matching-py-1.0");
    }

    @Test
    void fallsBackToRuleBasedWhenRemoteFails() {
        MatchingFeignClient client = mock(MatchingFeignClient.class);
        when(client.analyze(any())).thenThrow(new RuntimeException("Connection refused"));

        RemoteAssociationAnalyzer remote = new RemoteAssociationAnalyzer(client);
        GuardedAssociationAnalyzer guarded = new GuardedAssociationAnalyzer(
                List.of(remote, new RuleBasedAssociationAnalyzer(AssociationProperties.defaults())),
                new AnalysisProperties("remote", Duration.ofSeconds(5), "rule-based")
        );

        AnalysisResult actual = guarded.analyse(AssociationAnalyzerContractTest.disputedContext());
        assertThat(actual.provider()).isEqualTo("rule-based");
    }
}
