package com.enterprise.ai.recommendation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Recommendation Service — personalised product suggestions powered by DJL.
 *
 * <p>Key capabilities (paper §3.2, §4.1, §5.3):
 * <ul>
 *   <li>Collaborative-filtering inference via Deep Java Library</li>
 *   <li>Redis response caching (68–72 % hit rate in experiments)</li>
 *   <li>Async processing for batch recommendation jobs</li>
 *   <li>Circuit-breaker fallback to popularity-based ranking</li>
 * </ul>
 * </p>
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableCaching
@EnableAsync
public class RecommendationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecommendationServiceApplication.class, args);
    }
}
