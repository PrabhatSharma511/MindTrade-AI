//package com.myapp.apigateway.security;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import org.apache.http.HttpHeaders;
//import org.springframework.cloud.gateway.filter.GatewayFilter;
//import org.springframework.cloud.gateway.filter.GatewayFilterChain;
//import org.springframework.http.HttpStatus;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//@Component
//public class JwtAuthenticationFilter implements GatewayFilter {
//
//    private final String SECRET = "VERY_SECRET_KEY_CHANGE_IN_PROD";
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//
//        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
//
//        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
//            return unauthorized(exchange);
//        }
//
//        String token = authHeader.substring(7);
//
//        try {
//            Claims claims = Jwts.parserBuilder()
//                    .setSigningKey(SECRET.getBytes())
//                    .build()
//                    .parseClaimsJws(token)
//                    .getBody();
//
//            exchange.getRequest().mutate()
//                    .header("X-USER-ID", claims.getSubject())
//                    .header("X-USER-ROLE", claims.get("role", String.class))
//                    .build();
//
//        } catch (Exception e) {
//            return unauthorized(exchange);
//        }
//
//        return chain.filter(exchange);
//    }
//
//    private Mono<Void> unauthorized(ServerWebExchange exchange) {
//        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//        return exchange.getResponse().setComplete();
//    }
//}


package com.myapp.apigateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationGatewayFilterFactory
        extends AbstractGatewayFilterFactory<JwtAuthenticationGatewayFilterFactory.Config> {

    private final String SECRET = "my-super-secure-jwt-secret-key-which-is-at-least-64-characters-long";


    public JwtAuthenticationGatewayFilterFactory() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            String authHeader = exchange.getRequest()
                    .getHeaders()
                    .getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return unauthorized(exchange);
            }

            String token = authHeader.substring(7);

            ServerWebExchange mutatedExchange;
            try {
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(SECRET.getBytes())                        .build()

                        .parseClaimsJws(token)
                        .getBody();

                mutatedExchange = exchange.mutate()
                        .request(r -> r
                                .header("X-USER-ID", claims.get("userId").toString())
                                .header("X-USER-ROLE", claims.get("role", String.class))
                                .header("X-TOKEN-VERSION", claims.get("tokenVersion").toString()))
                        .build();

            } catch (Exception e) {
                return unauthorized(exchange);
            }

            return chain.filter(mutatedExchange);
        };
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();

    }
    public static class Config {}
}

