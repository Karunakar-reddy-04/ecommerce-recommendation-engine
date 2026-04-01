package com.ecommerce.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    /**
     * Kafka topic for raw user behavior events
     * Partitioned by userId to ensure ordered processing per user
     */
    @Bean
    public NewTopic userBehaviorTopic() {
        return TopicBuilder.name("user-behavior-events")
            .partitions(6)        // 6 partitions for parallel consumer processing
            .replicas(1)          // 1 replica for local dev; use 3 in production
            .build();
    }

    /**
     * Kafka topic for processed preference updates
     */
    @Bean
    public NewTopic preferenceUpdateTopic() {
        return TopicBuilder.name("preference-updates")
            .partitions(3)
            .replicas(1)
            .build();
    }

    /**
     * Dead letter topic for failed events
     */
    @Bean
    public NewTopic deadLetterTopic() {
        return TopicBuilder.name("user-behavior-events.DLT")
            .partitions(1)
            .replicas(1)
            .build();
    }

    @Bean
    public ProducerFactory<String, String> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.RETRIES_CONFIG, 3);
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}
