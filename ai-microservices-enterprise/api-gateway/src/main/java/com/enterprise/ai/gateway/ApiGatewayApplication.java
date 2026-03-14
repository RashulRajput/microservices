package com.enterprise.ai.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway — single entry point for all AI microservices.
 *
 * <p>Handles routing, JWT authentication, rate limiting and
 * circuit-breaking before forwarding requests to downstream services.</p>
 *
 * @author Rashul Rajput, Ayush Pallav Pandey, Karan Singh Rana, Sushil Kumar Garg
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
