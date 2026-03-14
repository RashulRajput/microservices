package com.enterprise.ai.fraud.controller;

import com.enterprise.ai.fraud.model.FraudAssessment;
import com.enterprise.ai.fraud.model.Transaction;
import com.enterprise.ai.fraud.service.FraudDetectionService;
import io.micrometer.core.annotation.Timed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Synchronous REST endpoint for on-demand fraud scoring.
 * The async Kafka path is handled by {@link com.enterprise.ai.fraud.kafka.TransactionConsumer}.
 */
@Slf4j
@RestController
@RequestMapping("/fraud")
@RequiredArgsConstructor
public class FraudDetectionController {

    private final FraudDetectionService fraudDetectionService;

    /**
     * Evaluate a single transaction for fraud synchronously.
     *
     * @param transaction the transaction payload
     * @return fraud assessment with score, risk level, and decision
     */
    @PostMapping("/evaluate")
    @Timed(value = "fraud.evaluate", description = "Time to evaluate a transaction")
    public ResponseEntity<FraudAssessment> evaluate(@RequestBody Transaction transaction) {
        log.debug("POST /fraud/evaluate txId={}", transaction.getTransactionId());
        FraudAssessment result = fraudDetectionService.evaluate(transaction);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Fraud Detection service is UP");
    }
}
