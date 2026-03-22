package com.myapp.apigateway.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class GatewaySecretGlobalFilter implements GlobalFilter {

    private static final String GATEWAY_SECRET = "VERY_SECRET_GATEWAY_KEY";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerWebExchange mutatedExchange = exchange.mutate()
            .request(r -> r.header("X-GATEWAY-SECRET", GATEWAY_SECRET))
            .build();

        return chain.filter(mutatedExchange);
    }
}
