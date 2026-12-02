package com.tounsiguide.locationservice.association;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Kafka consumer error handling &amp; Dead-Letter Topic configuration (Phase 9).
 * Active only when {@code tounsiguide.events.mode=kafka}.
 * Retries 3 times (1s interval) before publishing the failed record to {@code tounsiguide.post-events.DLT}.
 */
@Configuration
@ConditionalOnProperty(name = "tounsiguide.events.mode", havingValue = "kafka")
public class KafkaConsumerConfig {

    @Bean
    public NewTopic postEventsDltTopic(
            @Value("${tounsiguide.events.topic:tounsiguide.post-events}") String topicName) {
        return TopicBuilder.name(topicName + ".DLT")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public CommonErrorHandler kafkaErrorHandler(KafkaOperations<Object, Object> kafkaOperations) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaOperations,
                (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));
        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 3L));
    }
}
