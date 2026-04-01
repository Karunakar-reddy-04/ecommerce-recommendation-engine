package com.ecommerce.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.ecommerce.model.Product;
import com.ecommerce.model.Recommendation;
import com.ecommerce.model.UserPreference;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserPreferenceRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<Product> embeddingStore;
    private final ProductRepository productRepository;
    private final UserPreferenceRepository userPreferenceRepository;

    private static final int TOP_K = 10;
    private static final double MIN_SCORE = 0.75;

    /**
     * Core recommendation method:
     * 1. Build user preference text from behavioral signals
     * 2. Generate LLM embedding for preference profile
     * 3. Find semantically similar products via vector search
     * 4. Return ranked recommendations
     */
    public List<Recommendation> getRecommendations(String userId, int limit) {
        log.info("Generating recommendations for user: {}", userId);

        // Step 1: Get or create user preference profile
        UserPreference preference = userPreferenceRepository
            .findByUserId(userId)
            .orElseGet(() -> createColdStartPreference(userId));

        // Step 2: Generate embedding for user preference text
        String preferenceText = buildPreferenceText(preference);
        Embedding queryEmbedding = embeddingModel.embed(preferenceText).content();

        log.debug("Preference text for user {}: {}", userId, preferenceText);

        // Step 3: Vector similarity search against product embeddings
        List<EmbeddingMatch<Product>> matches = embeddingStore.findRelevant(
            queryEmbedding, Math.min(limit * 2, TOP_K), MIN_SCORE
        );

        // Step 4: Map to recommendations and filter already-seen products
        List<String> seenProductIds = preference.getViewedProductIds();

        return matches.stream()
            .filter(match -> !seenProductIds.contains(match.embedded().getId()))
            .limit(limit)
            .map(match -> Recommendation.builder()
                .productId(match.embedded().getId())
                .name(match.embedded().getName())
                .price(match.embedded().getPrice())
                .imageUrl(match.embedded().getImageUrl())
                .category(match.embedded().getCategory())
                .similarityScore(match.score())
                .reasoning(generateReasoning(preference, match.embedded()))
                .build())
            .collect(Collectors.toList());
    }

    /**
     * Builds a natural language preference profile from user behavioral signals
     * This text is then embedded and used for semantic similarity search
     */
    private String buildPreferenceText(UserPreference preference) {
        StringBuilder sb = new StringBuilder("User is interested in: ");

        if (!preference.getViewedCategories().isEmpty()) {
            sb.append(String.join(", ", preference.getViewedCategories())).append(". ");
        }
        if (!preference.getSearchQueries().isEmpty()) {
            sb.append("Searched for: ").append(String.join(", ", preference.getSearchQueries())).append(". ");
        }
        if (!preference.getCartCategories().isEmpty()) {
            sb.append("Added to cart from: ").append(String.join(", ", preference.getCartCategories())).append(". ");
        }
        if (preference.getPriceRangeMin() != null) {
            sb.append(String.format("Budget range: $%.0f - $%.0f. ",
                preference.getPriceRangeMin(), preference.getPriceRangeMax()));
        }

        return sb.toString();
    }

    /**
     * Cold start strategy: use first search query or default to popular categories
     */
    private UserPreference createColdStartPreference(String userId) {
        log.info("Creating cold start preference for new user: {}", userId);
        return UserPreference.builder()
            .userId(userId)
            .viewedCategories(List.of("popular", "trending", "new arrivals"))
            .searchQueries(List.of())
            .cartCategories(List.of())
            .viewedProductIds(List.of())
            .build();
    }

    /**
     * Generates human-readable reasoning for why a product was recommended
     */
    private String generateReasoning(UserPreference pref, Product product) {
        if (pref.getViewedCategories().contains(product.getCategory())) {
            return "Matches your interest in " + product.getCategory();
        }
        if (!pref.getSearchQueries().isEmpty()) {
            return "Similar to what you've been searching for";
        }
        return "Recommended based on your browsing history";
    }

    /**
     * Seeds the vector store with product embeddings
     * Called once during setup or when catalog changes
     */
    public void seedProductEmbeddings() {
        log.info("Starting product embedding generation...");
        List<Product> products = productRepository.findAll();

        for (Product product : products) {
            String productText = buildProductText(product);
            Embedding embedding = embeddingModel.embed(productText).content();
            embeddingStore.add(embedding, product);
            log.info("Embedded product: {}", product.getName());
        }

        log.info("Product embedding complete. {} products indexed.", products.size());
    }

    private String buildProductText(Product product) {
        return String.format("%s. Category: %s. Description: %s. Tags: %s",
            product.getName(),
            product.getCategory(),
            product.getDescription(),
            String.join(", ", product.getTags())
        );
    }
}
