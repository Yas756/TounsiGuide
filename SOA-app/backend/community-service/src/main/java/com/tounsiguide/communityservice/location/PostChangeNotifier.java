package com.tounsiguide.communityservice.location;

import com.tounsiguide.communityservice.location.PostChangedEvent.PostEventType;
import com.tounsiguide.communityservice.location.feign.PostChangeFeignClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
 * Tells the Location &amp; Matching Service that a post or one of its comments changed.
 *
 * <p>Controlled by {@code tounsiguide.events.mode} ({@code ${EVENTS_MODE:http}}):
 * <ul>
 *   <li>{@code http} (default, local &amp; E2E): sends {@code POST /internal/posts/{postId}/changed}
 *       via {@link PostChangeFeignClient} (Phase 6).</li>
 *   <li>{@code kafka} (Compose / async): publishes a {@link PostChangedEvent} JSON message
 *       to {@code tounsiguide.post-events} keyed by {@code postId} (Phase 8).</li>
 * </ul>
 *
 * <p>Fire-and-forget: dispatched after the transaction commits, on a background thread,
 * and a failure is only logged so it never fails or slows the user's request.</p>
 */
@Component
public class PostChangeNotifier implements DisposableBean {

    public static final String DEFAULT_TOPIC = "tounsiguide.post-events";

    private static final Logger log = LoggerFactory.getLogger(PostChangeNotifier.class);

    private final PostChangeFeignClient feignClient;
    private final KafkaTemplate<String, PostChangedEvent> kafkaTemplate;
    private final String eventsMode;
    private final String topic;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    @Autowired
    public PostChangeNotifier(
            PostChangeFeignClient feignClient,
            ObjectProvider<KafkaTemplate<String, PostChangedEvent>> kafkaTemplateProvider,
            @Value("${tounsiguide.events.mode:http}") String eventsMode,
            @Value("${tounsiguide.events.topic:" + DEFAULT_TOPIC + "}") String topic) {
        this(feignClient, kafkaTemplateProvider != null ? kafkaTemplateProvider.getIfAvailable() : null,
                eventsMode, topic);
    }

    public PostChangeNotifier(PostChangeFeignClient feignClient) {
        this(feignClient, (KafkaTemplate<String, PostChangedEvent>) null, "http", DEFAULT_TOPIC);
    }

    PostChangeNotifier(
            PostChangeFeignClient feignClient,
            KafkaTemplate<String, PostChangedEvent> kafkaTemplate,
            String eventsMode,
            String topic) {
        this.feignClient = feignClient;
        this.kafkaTemplate = kafkaTemplate;
        this.eventsMode = eventsMode == null ? "http" : eventsMode;
        this.topic = topic == null || topic.isBlank() ? DEFAULT_TOPIC : topic;
    }

    public void postChanged(Long postId) {
        postChanged(postId, PostEventType.UPDATED, null, null);
    }

    public void postChanged(Long postId, PostEventType type, Long locationId, String authorId) {
        if (postId == null) {
            return;
        }
        PostChangedEvent event = PostChangedEvent.of(
                postId, type == null ? PostEventType.UPDATED : type, locationId, authorId);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendInBackground(event);
                }
            });
        } else {
            sendInBackground(event);
        }
    }

    private void sendInBackground(PostChangedEvent event) {
        try {
            executor.execute(() -> send(event));
        } catch (RejectedExecutionException exception) {
            log.warn("Change of post {} not sent (shutting down)", event.postId());
        }
    }

    void send(Long postId) {
        if (postId == null) {
            return;
        }
        send(PostChangedEvent.of(postId, PostEventType.UPDATED, null, null));
    }

    void send(PostChangedEvent event) {
        if ("kafka".equalsIgnoreCase(eventsMode)) {
            sendKafka(event);
            return;
        }
        sendHttp(event.postId());
    }

    private void sendHttp(Long postId) {
        try {
            feignClient.notifyPostChanged(postId);
        } catch (RuntimeException exception) {
            log.warn("Could not notify the Location Service that post {} changed: {}", postId, exception.getMessage());
        }
    }

    private void sendKafka(PostChangedEvent event) {
        if (kafkaTemplate == null) {
            log.warn("Kafka mode is enabled but no KafkaTemplate is available; dropping event for post {}",
                    event.postId());
            return;
        }
        try {
            kafkaTemplate.send(topic, String.valueOf(event.postId()), event)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.warn("Could not publish {} for post {} to topic {}: {}",
                                    event.type(), event.postId(), topic, ex.getMessage());
                        }
                    });
        } catch (RuntimeException exception) {
            log.warn("Could not publish {} for post {} to topic {}: {}",
                    event.type(), event.postId(), topic, exception.getMessage());
        }
    }

    @Override
    public void destroy() {
        executor.shutdown();
    }
}
