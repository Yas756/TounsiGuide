package com.tounsiguide.locationservice.association;

import com.tounsiguide.locationservice.association.PostChangedEvent.PostEventType;
import com.tounsiguide.locationservice.community.CommunityServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class PostChangedEventListenerTest {

    private final AssociationAnalysisJob job = mock(AssociationAnalysisJob.class);
    private final PostChangedEventListener listener = new PostChangedEventListener(job);

    @Test
    void delegatesToAssociationAnalysisJob() {
        PostChangedEvent event = new PostChangedEvent(
                42L, PostEventType.CREATED, 7L, "user-12", Instant.parse("2026-11-29T22:30:00Z"));

        listener.onPostChanged(event);

        verify(job).postChanged(42L);
    }

    @Test
    void ignoresNullOrMissingPostId() {
        listener.onPostChanged(null);
        listener.onPostChanged(new PostChangedEvent(null, PostEventType.UPDATED, null, null, Instant.now()));

        verifyNoInteractions(job);
    }

    @Test
    void propagatesTransientFailuresSoKafkaRetriesAndRoutesToDlt() {
        doThrow(new CommunityServiceUnavailableException(new RuntimeException("down"))).when(job).postChanged(99L);

        assertThatThrownBy(() -> listener.onPostChanged(
                new PostChangedEvent(99L, PostEventType.UPDATED, null, null, Instant.now())))
                .isInstanceOf(CommunityServiceUnavailableException.class);
    }

    @Test
    void deserializesCommunityEventJsonWithoutTypeHeaders() {
        String json = """
                {"postId":42,"type":"CREATED","locationId":7,"authorId":"user-12","occurredAt":"2026-11-29T22:30:00Z"}
                """;
        try (JacksonJsonDeserializer<PostChangedEvent> deserializer = new JacksonJsonDeserializer<>(PostChangedEvent.class)) {
            deserializer.configure(Map.of(
                    "spring.json.trusted.packages", "*",
                    "spring.json.use.type.headers", false
            ), false);

            PostChangedEvent decoded = deserializer.deserialize("tounsiguide.post-events", json.getBytes(StandardCharsets.UTF_8));

            assertThat(decoded).isNotNull();
            assertThat(decoded.postId()).isEqualTo(42L);
            assertThat(decoded.type()).isEqualTo(PostEventType.CREATED);
            assertThat(decoded.locationId()).isEqualTo(7L);
            assertThat(decoded.authorId()).isEqualTo("user-12");
            assertThat(decoded.occurredAt()).isEqualTo(Instant.parse("2026-11-29T22:30:00Z"));
        }
    }
}
