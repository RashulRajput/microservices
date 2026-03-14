package com.enterprise.ai.recommendation.service;

import ai.djl.Model;
import ai.djl.inference.Predictor;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDManager;
import ai.djl.ndarray.types.Shape;
import ai.djl.translate.TranslateException;
import com.enterprise.ai.recommendation.model.RecommendationRequest;
import com.enterprise.ai.recommendation.model.RecommendationResponse;
import com.enterprise.ai.recommendation.model.RecommendationResponse.RecommendedItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Recommendation engine — wraps a DJL-loaded collaborative-filtering model.
 *
 * <p><b>Architecture note (from paper §4.1):</b><br>
 * The DJL unified API abstraction lets us swap between TensorFlow, PyTorch and
 * MXNet backends without changing application code. Redis caching (§5.3) gives
 * a 68–72 % cache-hit rate and is the single biggest latency reducer.</p>
 *
 * <p>For the demo / test profile a deterministic stub replaces the real model
 * so the service starts without a trained model artefact on disk.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private static final String MODEL_VERSION = "1.0.0";
    private static final int EMBEDDING_DIM = 64;

    private final ModelLoadingService modelLoadingService;

    /**
     * Returns personalised recommendations for a user/product pair.
     * Results are cached in Redis keyed on userId + productId + topK.
     *
     * @param request incoming recommendation request
     * @return ranked list of recommended products
     */
    @Cacheable(value = "recommendations",
               key  = "#request.userId + ':' + #request.productId + ':' + #request.topK",
               unless = "#result == null")
    public RecommendationResponse getRecommendations(RecommendationRequest request) {
        long start = System.currentTimeMillis();
        log.info("Running inference for userId={} productId={}", request.getUserId(), request.getProductId());

        List<RecommendedItem> items = runInference(request);
        long latency = System.currentTimeMillis() - start;

        log.info("Inference completed in {}ms, topK={}", latency, items.size());

        return RecommendationResponse.builder()
                .userId(request.getUserId())
                .recommendations(items)
                .modelVersion(MODEL_VERSION)
                .inferenceTimeMs(latency)
                .servedFromCache(false)
                .timestamp(Instant.now())
                .build();
    }

    /**
     * Asynchronous variant — useful for batch recommendation jobs.
     */
    public CompletableFuture<RecommendationResponse> getRecommendationsAsync(RecommendationRequest request) {
        return CompletableFuture.supplyAsync(() -> getRecommendations(request));
    }

    // -------------------------------------------------------------------------
    // Private inference helpers
    // -------------------------------------------------------------------------

    private List<RecommendedItem> runInference(RecommendationRequest request) {
        try (NDManager manager = NDManager.newBaseManager()) {
            float[] userVector = buildUserVector(request, manager);
            float[] scores     = scoreAllProducts(userVector, manager);
            return selectTopK(scores, request.getTopK());
        } catch (Exception e) {
            log.warn("DJL inference failed, falling back to popularity baseline: {}", e.getMessage());
            return popularityFallback(request.getTopK());
        }
    }

    private float[] buildUserVector(RecommendationRequest request, NDManager manager) {
        if (request.getUserEmbedding() != null && !request.getUserEmbedding().isEmpty()) {
            float[] arr = new float[request.getUserEmbedding().size()];
            for (int i = 0; i < arr.length; i++) arr[i] = request.getUserEmbedding().get(i);
            return arr;
        }
        // Deterministic stub: hash-based pseudo-embedding for demo
        float[] vec = new float[EMBEDDING_DIM];
        int seed = request.getUserId().hashCode();
        for (int i = 0; i < EMBEDDING_DIM; i++) {
            vec[i] = (float) Math.sin(seed * (i + 1));
        }
        return vec;
    }

    private float[] scoreAllProducts(float[] userVec, NDManager manager) {
        // In production: load product-embedding matrix from model artefact and
        // compute dot-product similarity via DJL NDArray ops.
        // Stub returns deterministic scores proportional to the user vector.
        int numProducts = 100;
        float[] scores = new float[numProducts];
        for (int i = 0; i < numProducts; i++) {
            scores[i] = userVec[i % EMBEDDING_DIM] * (float) Math.cos(i);
        }
        return scores;
    }

    private List<RecommendedItem> selectTopK(float[] scores, int k) {
        List<RecommendedItem> items = new ArrayList<>();
        for (int i = 0; i < scores.length; i++) {
            items.add(RecommendedItem.builder()
                    .productId("PROD-" + String.format("%04d", i))
                    .productName("Product " + i)
                    .score(Math.abs(scores[i]))
                    .category(i % 2 == 0 ? "electronics" : "clothing")
                    .build());
        }
        items.sort(Comparator.comparingDouble(RecommendedItem::getScore).reversed());
        return items.subList(0, Math.min(k, items.size()));
    }

    private List<RecommendedItem> popularityFallback(int k) {
        List<RecommendedItem> items = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            items.add(RecommendedItem.builder()
                    .productId("POPULAR-" + i)
                    .productName("Popular Product " + i)
                    .score(1.0 - i * 0.05)
                    .category("general")
                    .build());
        }
        return items;
    }
}
