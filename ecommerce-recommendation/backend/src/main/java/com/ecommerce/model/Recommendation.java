package com.ecommerce.model;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recommendation {

    private String productId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private String category;

    /**
     * Cosine similarity score from vector search (0.0 - 1.0)
     * Higher = more semantically similar to user preference profile
     */
    private double similarityScore;

    /**
     * Human-readable explanation of why this product was recommended
     * Generated based on which behavioral signals drove the recommendation
     */
    private String reasoning;
}
