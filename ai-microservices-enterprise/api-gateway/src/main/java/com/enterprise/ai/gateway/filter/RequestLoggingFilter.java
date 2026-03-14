package com.enterprise.ai.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Global filter that logs each request with method, path, and latency.
 * Runs at highest precedence (order = -1).
 */
@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        long startTime = Instant.now().toEpochMilli();

        log.info("Incoming request: {} {} from {}",
            request.getMethod(),
            request.getURI().getPath(),
            request.getRemoteAddress());

        return chain.filter(exchange).doFinally(signalType -> {
            long latency = Instant.now().toEpochMilli() - startTime;
            log.info("Completed {} {} — {}ms | signal={}",
                request.getMethod(),
                request.getURI().getPath(),
                latency,
                signalType);
        });
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
