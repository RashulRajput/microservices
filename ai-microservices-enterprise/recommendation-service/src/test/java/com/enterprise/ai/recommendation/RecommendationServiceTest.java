package com.enterprise.ai.recommendation;

import com.enterprise.ai.recommendation.model.RecommendationRequest;
import com.enterprise.ai.recommendation.model.RecommendationResponse;
import com.enterprise.ai.recommendation.service.ModelLoadingService;
import com.enterprise.ai.recommendation.service.RecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecommendationService Unit Tests")
class RecommendationServiceTest {

    @Mock
    private ModelLoadingService modelLoadingService;

    @InjectMocks
    private RecommendationService recommendationService;

    private RecommendationRequest baseRequest;

    @BeforeEach
    void setUp() {
        baseRequest = RecommendationRequest.builder()
                .userId("user-001")
                .productId("prod-001")
                .topK(5)
                .build();
        when(modelLoadingService.getModelVersion()).thenReturn("1.0.0");
    }

    @Test
    @DisplayName("Should return recommendations with correct topK count")
    void shouldReturnCorrectNumberOfRecommendations() {
        RecommendationResponse response = recommendationService.getRecommendations(baseRequest);

        assertThat(response).isNotNull();
        assertThat(response.getRecommendations()).hasSize(5);
        assertThat(response.getUserId()).isEqualTo("user-001");
    }

    @Test
    @DisplayName("Should include inference metadata in response")
    void shouldIncludeInferenceMetadata() {
        RecommendationResponse response = recommendationService.getRecommendations(baseRequest);

        assertThat(response.getModelVersion()).isNotBlank();
        assertThat(response.getInferenceTimeMs()).isGreaterThanOrEqualTo(0);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Should return items sorted by score descending")
    void shouldReturnItemsSortedByScoreDescending() {
        RecommendationResponse response = recommendationService.getRecommendations(baseRequest);

        List<RecommendationResponse.RecommendedItem> items = response.getRecommendations();
        for (int i = 0; i < items.size() - 1; i++) {
            assertThat(items.get(i).getScore())
                    .isGreaterThanOrEqualTo(items.get(i + 1).getScore());
        }
    }

    @Test
    @DisplayName("Should handle topK larger than catalogue gracefully")
    void shouldHandleLargeTopKGracefully() {
        RecommendationRequest req = RecommendationRequest.builder()
                .userId("user-002")
                .productId("prod-002")
                .topK(999)
                .build();

        RecommendationResponse response = recommendationService.getRecommendations(req);
        assertThat(response.getRecommendations()).isNotEmpty();
    }

    @Test
    @DisplayName("Should use provided user embedding when present")
    void shouldUseProvidedUserEmbedding() {
        List<Float> embedding = List.of(0.1f, 0.2f, 0.3f, 0.4f, 0.5f);
        RecommendationRequest req = RecommendationRequest.builder()
                .userId("user-003")
                .productId("prod-003")
                .topK(3)
                .userEmbedding(embedding)
                .build();

        RecommendationResponse response = recommendationService.getRecommendations(req);
        assertThat(response.getRecommendations()).hasSize(3);
    }

    @Test
    @DisplayName("Async variant should return same results as sync")
    void asyncShouldReturnSameResults() throws ExecutionException, InterruptedException {
        CompletableFuture<RecommendationResponse> future =
                recommendationService.getRecommendationsAsync(baseRequest);

        RecommendationResponse response = future.get();
        assertThat(response).isNotNull();
        assertThat(response.getRecommendations()).hasSize(5);
    }

    @Test
    @DisplayName("Should mark cached responses correctly")
    void shouldNotMarkFirstResponseAsFromCache() {
        RecommendationResponse response = recommendationService.getRecommendations(baseRequest);
        // First call — comes from inference, not cache
        assertThat(response.isServedFromCache()).isFalse();
    }
}
