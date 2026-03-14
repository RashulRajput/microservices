package com.enterprise.ai.recommendation.controller;

import com.enterprise.ai.recommendation.model.RecommendationRequest;
import com.enterprise.ai.recommendation.model.RecommendationResponse;
import com.enterprise.ai.recommendation.service.RecommendationService;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

/**
 * RESTful controller for the recommendation engine.
 *
 * <p>Exposes two endpoints:
 * <ul>
 *   <li>POST /recommendations — synchronous, cached response</li>
 *   <li>POST /recommendations/async — non-blocking for batch jobs</li>
 * </ul>
 *
 * Security: JWT bearer token validated upstream by API Gateway.
 * </p>
 */
@Slf4j
@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    /**
     * Returns personalised product recommendations.
     *
     * @param request user + product context
     * @return ranked list of recommended products with inference metadata
     */
    @PostMapping
    @Timed(value = "recommendation.request", description = "Time to serve recommendation")
    public ResponseEntity<RecommendationResponse> getRecommendations(
            @Validated @RequestBody RecommendationRequest request) {

        log.debug("POST /recommendations userId={}", request.getUserId());
        RecommendationResponse response = recommendationService.getRecommendations(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Non-blocking variant — returns a 202 Accepted with a future result.
     */
    @PostMapping("/async")
    public CompletableFuture<ResponseEntity<RecommendationResponse>> getRecommendationsAsync(
            @RequestBody RecommendationRequest request) {

        return recommendationService.getRecommendationsAsync(request)
                .thenApply(ResponseEntity::ok);
    }

    /**
     * Health check for circuit-breaker fallback.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Recommendation service is UP");
    }
}
