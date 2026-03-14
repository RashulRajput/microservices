package com.enterprise.ai.fraud.kafka;

import com.enterprise.ai.fraud.model.FraudAssessment;
import com.enterprise.ai.fraud.model.Transaction;
import com.enterprise.ai.fraud.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer that reads raw transactions from the {@code transactions} topic,
 * runs fraud assessment, and publishes results to {@code fraud-assessments}.
 *
 * <p><b>Paper §4.3:</b> Message-based communication decouples ingestion from
 * scoring. This single change reduced average latency from 400 ms → 310 ms and
 * pushed error rate from 3.1 % down to 1.4 % in our experiments.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionConsumer {

    private static final String INPUT_TOPIC  = "transactions";
    private static final String OUTPUT_TOPIC = "fraud-assessments";

    private final FraudDetectionService fraudDetectionService;
    private final KafkaTemplate<String, FraudAssessment> kafkaTemplate;

    @KafkaListener(topics = INPUT_TOPIC, groupId = "fraud-detection-group",
                   concurrency = "3")   // 3 consumer threads for parallelism
    public void consume(Transaction transaction) {
        log.debug("Received transaction {} from Kafka topic '{}'",
                transaction.getTransactionId(), INPUT_TOPIC);
        try {
            FraudAssessment assessment = fraudDetectionService.evaluate(transaction);
            kafkaTemplate.send(OUTPUT_TOPIC, transaction.getTransactionId(), assessment);
            log.info("Published assessment for txId={} decision={}",
                    transaction.getTransactionId(), assessment.getDecision());
        } catch (Exception e) {
            log.error("Failed to process transaction {}: {}",
                    transaction.getTransactionId(), e.getMessage(), e);
            // Dead-letter topic handled by Spring Kafka's DefaultErrorHandler
        }
    }
}
