package com.tounsiguide.communityservice.location;

import com.tounsiguide.communityservice.location.PostChangedEvent.PostEventType;
import com.tounsiguide.communityservice.location.feign.PostChangeFeignClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostChangeNotifierKafkaTest {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, PostChangedEvent> kafkaTemplate = mock(KafkaTemplate.class);
    private final PostChangeFeignClient feignClient = mock(PostChangeFeignClient.class);

    private PostChangeNotifier notifier;

    @AfterEach
    void tearDown() {
        if (notifier != null) {
            notifier.destroy();
        }
    }

    @Test
    void kafkaModePublishesPostChangedEventKeyedByPostIdWithoutCallingHttp() {
        when(kafkaTemplate.send(eq("tounsiguide.post-events"), eq("42"), any(PostChangedEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(mock(SendResult.class)));

        notifier = new PostChangeNotifier(feignClient, kafkaTemplate, "kafka", "tounsiguide.post-events");
        PostChangedEvent event = new PostChangedEvent(42L, PostEventType.CREATED, 7L, "user-1", Instant.now());

        notifier.send(event);

        ArgumentCaptor<PostChangedEvent> captor = ArgumentCaptor.forClass(PostChangedEvent.class);
        verify(kafkaTemplate).send(eq("tounsiguide.post-events"), eq("42"), captor.capture());
        verify(feignClient, never()).notifyPostChanged(42L);
        assertThat(captor.getValue().postId()).isEqualTo(42L);
        assertThat(captor.getValue().type()).isEqualTo(PostEventType.CREATED);
        assertThat(captor.getValue().locationId()).isEqualTo(7L);
        assertThat(captor.getValue().authorId()).isEqualTo("user-1");
        assertThat(captor.getValue().occurredAt()).isNotNull();
    }

    @Test
    void kafkaFailureNeverThrowsToCaller() {
        when(kafkaTemplate.send(eq("tounsiguide.post-events"), eq("99"), any(PostChangedEvent.class)))
                .thenThrow(new RuntimeException("Broker unavailable"));

        notifier = new PostChangeNotifier(feignClient, kafkaTemplate, "kafka", "tounsiguide.post-events");

        assertThatCode(() -> notifier.send(PostChangedEvent.of(99L, PostEventType.DELETED, null, "user-2")))
                .doesNotThrowAnyException();
    }

    @Test
    void httpModeCallsFeignClientAndSkipsKafka() {
        notifier = new PostChangeNotifier(feignClient, kafkaTemplate, "http", "tounsiguide.post-events");

        notifier.send(PostChangedEvent.of(15L, PostEventType.UPDATED, 3L, "user-1"));

        verify(feignClient).notifyPostChanged(15L);
        verify(kafkaTemplate, never()).send(any(), any(), any());
    }

    @Test
    void postChangedEventSerializesToExpectedJsonShape() {
        try (JacksonJsonSerializer<PostChangedEvent> serializer = new JacksonJsonSerializer<>()) {
            PostChangedEvent event = new PostChangedEvent(
                    42L, PostEventType.CREATED, 7L, "user-12", Instant.parse("2026-11-29T22:30:00Z"));
            byte[] bytes = serializer.serialize("tounsiguide.post-events", event);
            String json = new String(bytes, StandardCharsets.UTF_8);

            assertThat(json)
                    .contains("\"postId\":42")
                    .contains("\"type\":\"CREATED\"")
                    .contains("\"locationId\":7")
                    .contains("\"authorId\":\"user-12\"")
                    .contains("\"occurredAt\":\"2026-11-29T22:30:00Z\"");
        }
    }
}
