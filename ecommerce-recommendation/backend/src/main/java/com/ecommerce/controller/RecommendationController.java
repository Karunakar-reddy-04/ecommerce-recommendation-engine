package com.ecommerce.controller;

import com.ecommerce.kafka.EventProducer;
import com.ecommerce.model.Recommendation;
import com.ecommerce.model.UserBehaviorEvent;
import com.ecommerce.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final EventProducer eventProducer;

    /**
     * GET /api/recommendations/{userId}
     * Returns personalized product recommendations for a user
     */
    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<Map<String, Object>> getRecommendations(
        @PathVariable String userId,
        @RequestParam(defaultValue = "10") int limit
    ) {
        log.info("Recommendation request for user: {}", userId);
        List<Recommendation> recommendations = recommendationService.getRecommendations(userId, limit);

        return ResponseEntity.ok(Map.of(
            "userId", userId,
            "recommendations", recommendations,
            "count", recommendations.size(),
            "strategy", "LLM_EMBEDDING",
            "generatedAt", java.time.Instant.now().toString()
        ));
    }

    /**
     * POST /api/events/track
     * Tracks a user behavior event and publishes to Kafka
     */
    @PostMapping("/events/track")
    public ResponseEntity<Map<String, String>> trackEvent(@Valid @RequestBody UserBehaviorEvent event) {
        log.debug("Tracking event: {} for user: {}", event.getEventType(), event.getUserId());
        eventProducer.publishBehaviorEvent(event);

        return ResponseEntity.accepted().body(Map.of(
            "status", "accepted",
            "message", "Event queued for processing"
        ));
    }

    /**
     * POST /api/admin/seed-embeddings
     * Seeds the product catalog with LLM embeddings (run once on setup)
     */
    @PostMapping("/admin/seed-embeddings")
    public ResponseEntity<Map<String, String>> seedEmbeddings() {
        log.info("Starting product embedding seeding...");
        recommendationService.seedProductEmbeddings();

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Product embeddings generated successfully"
        ));
    }

    /**
     * GET /api/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "recommendation-engine"));
    }
}
