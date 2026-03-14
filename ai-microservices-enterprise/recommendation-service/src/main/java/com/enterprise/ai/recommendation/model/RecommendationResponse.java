package com.enterprise.ai.recommendation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Response returned by the recommendation engine.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {

    private String userId;
    private List<RecommendedItem> recommendations;
    private String modelVersion;
    private long inferenceTimeMs;
    private boolean servedFromCache;
    private Instant timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendedItem {
        private String productId;
        private String productName;
        private double score;       // similarity / relevance score [0,1]
        private String category;
    }
}
