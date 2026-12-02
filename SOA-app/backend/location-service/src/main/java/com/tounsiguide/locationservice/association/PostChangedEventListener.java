package com.tounsiguide.locationservice.association;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes {@link PostChangedEvent} messages from {@code tounsiguide.post-events} (Phase 9)
 * and delegates to {@link AssociationAnalysisJob#postChanged(long)} — the exact same idempotent
 * handler used by {@link InternalPostController}.
 */
@Component
@ConditionalOnProperty(name = "tounsiguide.events.mode", havingValue = "kafka")
public class PostChangedEventListener {

    private static final Logger log = LoggerFactory.getLogger(PostChangedEventListener.class);

    private final AssociationAnalysisJob job;

    public PostChangedEventListener(AssociationAnalysisJob job) {
        this.job = job;
    }

    @KafkaListener(
            topics = "${tounsiguide.events.topic:tounsiguide.post-events}",
            groupId = "${spring.kafka.consumer.group-id:location-service}"
    )
    public void onPostChanged(PostChangedEvent event) {
        if (event == null || event.postId() == null) {
            log.warn("Ignoring PostChangedEvent with missing postId: {}", event);
            return;
        }
        log.debug("Received {} for post {} from Kafka", event.type(), event.postId());
        job.postChanged(event.postId());
    }
}
