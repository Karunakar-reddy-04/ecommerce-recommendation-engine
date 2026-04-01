package com.ecommerce.kafka;

import com.ecommerce.model.UserBehaviorEvent;
import com.ecommerce.service.UserPreferenceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EventConsumer {

    private final UserPreferenceService userPreferenceService;
    private final ObjectMapper objectMapper;

    /**
     * Consumes user behavior events from Kafka and updates preference profiles.
     * Each event updates the user's preference embedding in near real-time.
     *
     * Consumer group ensures events are processed by only one instance
     * even when scaled horizontally.
     */
    @KafkaListener(
        topics = EventProducer.USER_BEHAVIOR_TOPIC,
        groupId = "preference-updater-group",
        concurrency = "3"   // 3 consumer threads for parallel processing
    )
    public void consumeBehaviorEvent(
        @Payload String message,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
        @Header(KafkaHeaders.OFFSET) long offset
    ) {
        try {
            UserBehaviorEvent event = objectMapper.readValue(message, UserBehaviorEvent.class);
            log.debug("Consumed event: type={} user={} partition={} offset={}",
                event.getEventType(), event.getUserId(), partition, offset);

            // Update user preference based on event type
            switch (event.getEventType()) {
                case VIEW     -> userPreferenceService.recordView(event);
                case CART_ADD -> userPreferenceService.recordCartAdd(event);
                case SEARCH   -> userPreferenceService.recordSearch(event);
                case PURCHASE -> userPreferenceService.recordPurchase(event);
                default       -> log.debug("Unhandled event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing Kafka event at offset {}: {}", offset, e.getMessage());
            // In production: send to Dead Letter Topic (DLT) for retry/investigation
        }
    }
}
