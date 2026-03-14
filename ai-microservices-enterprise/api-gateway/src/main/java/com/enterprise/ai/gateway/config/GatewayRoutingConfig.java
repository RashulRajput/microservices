package com.enterprise.ai.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Defines all route mappings for downstream microservices.
 * Routes are prefixed with /api/v1/ and forwarded via Eureka service discovery.
 */
@Configuration
public class GatewayRoutingConfig {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            // Recommendation Service
            .route("recommendation-service", r -> r
                .path("/api/v1/recommendations/**")
                .filters(f -> f
                    .stripPrefix(3)
                    .circuitBreaker(c -> c.setName("recommendationCB")
                        .setFallbackUri("forward:/fallback/recommendations"))
                    .requestRateLimiter(rl -> rl.setRateLimiter(redisRateLimiter())))
                .uri("lb://recommendation-service"))
            // Fraud Detection Service
            .route("fraud-detection-service", r -> r
                .path("/api/v1/fraud/**")
                .filters(f -> f
                    .stripPrefix(3)
                    .circuitBreaker(c -> c.setName("fraudCB")
                        .setFallbackUri("forward:/fallback/fraud")))
                .uri("lb://fraud-detection-service"))
            // Product Catalog Service
            .route("product-catalog-service", r -> r
                .path("/api/v1/products/**")
                .filters(f -> f.stripPrefix(3))
                .uri("lb://product-catalog-service"))
            // Search Service
            .route("search-service", r -> r
                .path("/api/v1/search/**")
                .filters(f -> f.stripPrefix(3))
                .uri("lb://search-service"))
            // Inventory Service
            .route("inventory-service", r -> r
                .path("/api/v1/inventory/**")
                .filters(f -> f.stripPrefix(3))
                .uri("lb://inventory-service"))
            .build();
    }

    /**
     * Redis-backed rate limiter: 10 requests/sec per user (burst 20).
     */
    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter redisRateLimiter() {
        return new org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter(10, 20);
    }
}
