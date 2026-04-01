package com.ecommerce.service;

import com.ecommerce.model.UserBehaviorEvent;
import com.ecommerce.model.UserPreference;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserPreferenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserPreferenceService {

    private final UserPreferenceRepository userPreferenceRepository;
    private final ProductRepository productRepository;

    /**
     * Records a product view event and updates user preference profile
     */
    @Async
    @Transactional
    public void recordView(UserBehaviorEvent event) {
        ensurePreferenceExists(event.getUserId());

        productRepository.findById(event.getProductId()).ifPresent(product -> {
            userPreferenceRepository.appendViewedCategory(
                event.getUserId(),
                product.getCategory(),
                event.getProductId()
            );
            log.debug("Recorded VIEW for user {} on product {}", event.getUserId(), event.getProductId());
        });
    }

    /**
     * Records a cart add event — strong positive signal for preference
     */
    @Async
    @Transactional
    public void recordCartAdd(UserBehaviorEvent event) {
        ensurePreferenceExists(event.getUserId());

        productRepository.findById(event.getProductId()).ifPresent(product -> {
            userPreferenceRepository.appendCartCategory(
                event.getUserId(),
                product.getCategory()
            );
            log.info("Recorded CART_ADD for user {} — category: {}", event.getUserId(), product.getCategory());
        });
    }

    /**
     * Records a search query — captures explicit user intent
     */
    @Async
    @Transactional
    public void recordSearch(UserBehaviorEvent event) {
        if (event.getSearchQuery() == null || event.getSearchQuery().isBlank()) return;

        ensurePreferenceExists(event.getUserId());
        userPreferenceRepository.appendSearchQuery(event.getUserId(), event.getSearchQuery());
        log.debug("Recorded SEARCH for user {}: '{}'", event.getUserId(), event.getSearchQuery());
    }

    /**
     * Records a purchase — strongest positive signal
     */
    @Async
    @Transactional
    public void recordPurchase(UserBehaviorEvent event) {
        ensurePreferenceExists(event.getUserId());
        // Purchase is handled by Lambda for embedding update
        // Here we just log and update local state
        log.info("Recorded PURCHASE for user {} on product {}", event.getUserId(), event.getProductId());
    }

    /**
     * Creates a default preference profile for new users (cold start)
     */
    @Transactional
    public UserPreference ensurePreferenceExists(String userId) {
        return userPreferenceRepository.findByUserId(userId).orElseGet(() -> {
            log.info("Creating new preference profile for user: {}", userId);
            UserPreference pref = UserPreference.builder()
                .userId(userId)
                .viewedCategories(List.of())
                .cartCategories(List.of())
                .searchQueries(List.of())
                .viewedProductIds(List.of())
                .purchasedProductIds(List.of())
                .build();
            return userPreferenceRepository.save(pref);
        });
    }
}
