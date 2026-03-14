package com.enterprise.ai.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Product document stored in MongoDB.
 * Embedding vector is pre-computed offline and stored alongside metadata
 * to enable fast similarity search in the Recommendation Service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class Product {

    @Id
    private String id;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private String currency;
    private int stockQuantity;
    private List<String> tags;
    private List<Float> embedding;   // 64-dim feature vector for similarity search
    private Instant createdAt;
    private Instant updatedAt;
    private boolean active;
}
