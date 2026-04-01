package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_preferences")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "user_id", unique = true, nullable = false)
    private String userId;

    /** Categories the user has viewed products in */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "viewed_categories", columnDefinition = "text[]")
    @Builder.Default
    private List<String> viewedCategories = new ArrayList<>();

    /** Categories the user has added to cart */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "cart_categories", columnDefinition = "text[]")
    @Builder.Default
    private List<String> cartCategories = new ArrayList<>();

    /** Search queries submitted by the user */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "search_queries", columnDefinition = "text[]")
    @Builder.Default
    private List<String> searchQueries = new ArrayList<>();

    /** Product IDs the user has already seen (to avoid re-recommending) */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "viewed_product_ids", columnDefinition = "text[]")
    @Builder.Default
    private List<String> viewedProductIds = new ArrayList<>();

    /** Product IDs the user has purchased */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "purchased_product_ids", columnDefinition = "text[]")
    @Builder.Default
    private List<String> purchasedProductIds = new ArrayList<>();

    /** Inferred price range from user browsing behavior */
    @Column(name = "price_range_min")
    private BigDecimal priceRangeMin;

    @Column(name = "price_range_max")
    private BigDecimal priceRangeMax;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
