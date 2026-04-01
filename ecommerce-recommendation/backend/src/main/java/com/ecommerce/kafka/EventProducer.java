package com.ecommerce.kafka;

import com.ecommerce.model.UserBehaviorEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public static final String USER_BEHAVIOR_TOPIC = "user-behavior-events";
    public static final String PREFERENCE_UPDATE_TOPIC = "preference-updates";

    /**
     * Publishes a user behavior event to Kafka
     * Events: VIEW, CLICK, CART_ADD, CART_REMOVE, PURCHASE, SEARCH
     */
    public void publishBehaviorEvent(UserBehaviorEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);

            // Use userId as partition key to ensure ordered processing per user
            kafkaTemplate.send(USER_BEHAVIOR_TOPIC, event.getUserId(), payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish event for user {}: {}", event.getUserId(), ex.getMessage());
                    } else {
                        log.debug("Published {} event for user {} to partition {}",
                            event.getEventType(),
                            event.getUserId(),
                            result.getRecordMetadata().partition());
                    }
                });
        } catch (Exception e) {
            log.error("Error serializing event: {}", e.getMessage());
        }
    }
}
