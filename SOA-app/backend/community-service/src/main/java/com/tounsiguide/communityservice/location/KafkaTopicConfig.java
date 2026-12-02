package com.tounsiguide.communityservice.location;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Declares the Kafka topic {@code tounsiguide.post-events} only when {@code tounsiguide.events.mode=kafka},
 * so local/E2E runs in {@code http} mode never attempt to contact a Kafka broker at startup.
 */
@Configuration
@ConditionalOnProperty(name = "tounsiguide.events.mode", havingValue = "kafka")
public class KafkaTopicConfig {

    @Bean
    public NewTopic postEventsTopic(
            @Value("${tounsiguide.events.topic:tounsiguide.post-events}") String topicName) {
        return TopicBuilder.name(topicName)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
