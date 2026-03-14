package com.enterprise.ai.fraud.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * Result of the fraud-detection inference pass.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudAssessment {

    public enum RiskLevel { LOW, MEDIUM, HIGH, CRITICAL }
    public enum Decision  { APPROVE, REVIEW, BLOCK }

    private String transactionId;
    private double fraudScore;          // [0.0 – 1.0]
    private RiskLevel riskLevel;
    private Decision decision;
    private List<String> riskFactors;   // human-readable explanations
    private long inferenceTimeMs;
    private String modelVersion;
    private Instant assessedAt;
}
