package com.banking.gateway.filter;

import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(
        LoggingFilter.class
    );

    @Override
    public Mono<Void> filter(
        ServerWebExchange exchange,
        GatewayFilterChain chain
    ) {
        ServerHttpRequest request = exchange.getRequest();
        logger.info(
            "[{}] {} {} | Headers: {}",
            LocalDateTime.now(),
            request.getMethod(),
            request.getURI(),
            request.getHeaders().toSingleValueMap()
        );

        long startTime = System.currentTimeMillis();

        return chain.filter(exchange).then(
            Mono.fromRunnable(() -> {
                long duration = System.currentTimeMillis() - startTime;
                logger.info(
                    "Response: {} | Duration: {}ms",
                    exchange.getResponse().getStatusCode(),
                    duration
                );
            })
        );
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
