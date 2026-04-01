package com.ecommerce.repository;

import com.ecommerce.model.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, String> {

    Optional<UserPreference> findByUserId(String userId);

    boolean existsByUserId(String userId);

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_preferences
        SET viewed_categories = array_append(viewed_categories, :category),
            viewed_product_ids = array_append(viewed_product_ids, :productId),
            updated_at = NOW()
        WHERE user_id = :userId
        """, nativeQuery = true)
    void appendViewedCategory(
        @Param("userId") String userId,
        @Param("category") String category,
        @Param("productId") String productId
    );

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_preferences
        SET cart_categories = array_append(cart_categories, :category),
            updated_at = NOW()
        WHERE user_id = :userId
        """, nativeQuery = true)
    void appendCartCategory(
        @Param("userId") String userId,
        @Param("category") String category
    );

    @Modifying
    @Transactional
    @Query(value = """
        UPDATE user_preferences
        SET search_queries = array_append(search_queries, :query),
            updated_at = NOW()
        WHERE user_id = :userId
        """, nativeQuery = true)
    void appendSearchQuery(
        @Param("userId") String userId,
        @Param("query") String query
    );
}
