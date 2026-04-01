package com.ecommerce.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBehaviorEvent {

    public enum EventType {
        VIEW,       // User viewed a product page
        CLICK,      // User clicked on a product
        CART_ADD,   // User added product to cart
        CART_REMOVE,// User removed product from cart
        PURCHASE,   // User completed a purchase
        SEARCH      // User performed a search
    }

    @NotBlank(message = "userId is required")
    private String userId;

    @NotNull(message = "eventType is required")
    private EventType eventType;

    private String productId;

    private String searchQuery;

    /** Time user spent on the product page in milliseconds */
    private Integer dwellTimeMs;

    /** Additional context: source page, position in list, etc. */
    private Map<String, Object> metadata;

    @Builder.Default
    private Instant timestamp = Instant.now();
}
