package com.enterprise.ai.recommendation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request payload for the recommendation endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationRequest {

    /** User identifier (hashed / anonymised before storage). */
    private String userId;

    /** ID of the product the user is currently viewing. */
    private String productId;

    /** Optional category filter (e.g. "electronics", "clothing"). */
    private String category;

    /** Maximum number of recommendations to return (default 10). */
    @Builder.Default
    private int topK = 10;

    /** Feature vector derived from user's interaction history. */
    private List<Float> userEmbedding;
}
