package com.ecommerce.controller;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductRepository productRepository;

    /**
     * GET /api/products
     * Returns full product catalog with optional category filter
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getProducts(
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String search,
        @RequestParam(defaultValue = "50") int limit
    ) {
        List<Product> products;

        if (category != null && !category.isBlank()) {
            products = productRepository.findByCategory(category);
        } else if (search != null && !search.isBlank()) {
            products = productRepository.findByNameContainingIgnoreCase(search);
        } else {
            products = productRepository.findAll();
        }

        // Apply limit
        if (products.size() > limit) {
            products = products.subList(0, limit);
        }

        return ResponseEntity.ok(Map.of(
            "products", products,
            "count", products.size()
        ));
    }

    /**
     * GET /api/products/{id}
     * Returns single product by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable String id) {
        return productRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/products/categories
     * Returns all distinct product categories
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getCategories() {
        List<String> categories = productRepository.findAllCategories();
        return ResponseEntity.ok(Map.of("categories", categories));
    }
}
