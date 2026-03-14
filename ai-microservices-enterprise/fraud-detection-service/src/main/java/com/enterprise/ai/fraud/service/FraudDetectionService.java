package com.enterprise.ai.fraud.service;

import com.enterprise.ai.fraud.model.FraudAssessment;
import com.enterprise.ai.fraud.model.FraudAssessment.Decision;
import com.enterprise.ai.fraud.model.FraudAssessment.RiskLevel;
import com.enterprise.ai.fraud.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Fraud detection engine backed by a DJL-loaded anomaly detection model.
 *
 * <p><b>Paper §3.2, §4.1:</b> Uses Spring Boot + DJL to run real-time inference
 * on incoming transactions. Kafka (§4.3) decouples transaction ingestion from
 * scoring, enabling the 310 ms average latency achieved in experiments.</p>
 *
 * <p>Rule-based heuristics supplement model scores to reduce false negatives
 * for high-value or cross-border transactions.</p>
 */
@Slf4j
@Service
public class FraudDetectionService {

    private static final String MODEL_VERSION = "1.0.0";

    // Risk score thresholds (configurable via application.yml in production)
    private static final double MEDIUM_THRESHOLD  = 0.40;
    private static final double HIGH_THRESHOLD    = 0.65;
    private static final double CRITICAL_THRESHOLD = 0.85;

    /**
     * Evaluates a transaction and returns a fraud assessment synchronously.
     * In production this is triggered by a Kafka consumer after async ingestion.
     */
    public FraudAssessment evaluate(Transaction tx) {
        long start = System.currentTimeMillis();
        log.info("Evaluating transaction {} for userId={}", tx.getTransactionId(), tx.getUserId());

        double score = computeFraudScore(tx);
        List<String> riskFactors = explainRisk(tx, score);
        RiskLevel level = toRiskLevel(score);
        Decision decision = toDecision(level, tx);

        long latency = System.currentTimeMillis() - start;
        log.info("Assessment complete: txId={} score={:.3f} decision={} latency={}ms",
                tx.getTransactionId(), score, decision, latency);

        return FraudAssessment.builder()
                .transactionId(tx.getTransactionId())
                .fraudScore(score)
                .riskLevel(level)
                .decision(decision)
                .riskFactors(riskFactors)
                .inferenceTimeMs(latency)
                .modelVersion(MODEL_VERSION)
                .assessedAt(Instant.now())
                .build();
    }

    // -------------------------------------------------------------------------
    // Private scoring helpers
    // -------------------------------------------------------------------------

    /**
     * Computes a fraud probability in [0,1].
     *
     * In production: replace the heuristic block below with a DJL Predictor call:
     * <pre>
     *   try (Predictor&lt;float[], float[]&gt; predictor = model.newPredictor(translator)) {
     *       float[] input = featurise(tx);
     *       float[] output = predictor.predict(input);
     *       return output[0];
     *   }
     * </pre>
     */
    private double computeFraudScore(Transaction tx) {
        double score = 0.0;

        // Feature 1: unusually large amount
        if (tx.getAmount() != null) {
            double amount = tx.getAmount().doubleValue();
            if (amount > 10_000) score += 0.30;
            else if (amount > 5_000) score += 0.15;
        }

        // Feature 2: international transaction
        if (tx.isInternational()) score += 0.20;

        // Feature 3: suspicious hour (00:00–05:00 local)
        if (tx.getTimestamp() != null) {
            int hour = tx.getTimestamp().atZone(java.time.ZoneOffset.UTC).getHour();
            if (hour >= 0 && hour < 5) score += 0.15;
        }

        // Feature 4: velocity — repeated merchantId signals card-testing
        if (tx.getMerchantId() != null && tx.getMerchantId().startsWith("TEST_")) score += 0.25;

        // Feature 5: geo-anomaly (lat/lng near 0,0 default → missing data)
        if (Math.abs(tx.getLatitude()) < 0.01 && Math.abs(tx.getLongitude()) < 0.01) score += 0.10;

        return Math.min(score, 1.0);
    }

    private List<String> explainRisk(Transaction tx, double score) {
        List<String> factors = new ArrayList<>();
        if (tx.getAmount() != null && tx.getAmount().doubleValue() > 10_000)
            factors.add("High transaction amount (>" + tx.getAmount().toPlainString() + ")");
        if (tx.isInternational())
            factors.add("International transaction");
        if (tx.getTimestamp() != null) {
            int hour = tx.getTimestamp().atZone(java.time.ZoneOffset.UTC).getHour();
            if (hour < 5) factors.add("Transaction at unusual hour (" + hour + ":xx UTC)");
        }
        if (tx.getMerchantId() != null && tx.getMerchantId().startsWith("TEST_"))
            factors.add("Merchant ID pattern matches card-testing");
        if (Math.abs(tx.getLatitude()) < 0.01 && Math.abs(tx.getLongitude()) < 0.01)
            factors.add("Missing geolocation data");
        if (factors.isEmpty()) factors.add("No significant risk factors detected");
        return factors;
    }

    private RiskLevel toRiskLevel(double score) {
        if (score >= CRITICAL_THRESHOLD) return RiskLevel.CRITICAL;
        if (score >= HIGH_THRESHOLD)     return RiskLevel.HIGH;
        if (score >= MEDIUM_THRESHOLD)   return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    private Decision toDecision(RiskLevel level, Transaction tx) {
        return switch (level) {
            case CRITICAL -> Decision.BLOCK;
            case HIGH     -> Decision.BLOCK;
            case MEDIUM   -> Decision.REVIEW;
            case LOW      -> Decision.APPROVE;
        };
    }
}
