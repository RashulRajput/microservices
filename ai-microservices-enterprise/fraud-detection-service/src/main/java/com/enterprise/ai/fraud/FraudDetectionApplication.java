package com.enterprise.ai.fraud;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Fraud Detection Service — real-time anomaly detection for financial transactions.
 *
 * <p>Key capabilities (paper §3.2, §4.1, §4.3):
 * <ul>
 *   <li>Synchronous REST endpoint for on-demand scoring</li>
 *   <li>Async Kafka consumer for high-throughput batch ingestion</li>
 *   <li>DJL-based model inference with heuristic rule overlay</li>
 *   <li>Dead-letter topic for failed messages</li>
 * </ul>
 * </p>
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableAsync
public class FraudDetectionApplication {

    public static void main(String[] args) {
        SpringApplication.run(FraudDetectionApplication.class, args);
    }
}
