package com.airflee.apigateway.filter;

import com.airflee.apigateway.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter implements GlobalFilter {
    private final JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path= exchange.getRequest().getURI().getPath();

        if(path.startsWith("/auth") || 
           path.startsWith("/payments/webhook") || 
           (path.startsWith("/flights") && exchange.getRequest().getMethod().name().equals("GET"))) {
            return chain.filter(exchange);
        }

        String authHeader= exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if(authHeader==null || !authHeader.startsWith("Bearer ")){
            return onError(exchange, "Missing token", HttpStatus.UNAUTHORIZED);
        }

        String token= authHeader.substring(7);

        try{
            Claims claims = jwtUtil.validateToken(token);

            String userId = claims.getSubject(); // from JWT
            String role = claims.get("role", String.class);

            exchange = exchange.mutate()
                    .request(r -> r.headers(headers -> {
                        headers.add("X-User-Id", userId);
                        headers.add("X-User-Role", role);
                    }))
                    .build();
        }
        catch (Exception e){
            return onError(exchange, "Invalid token", HttpStatus.UNAUTHORIZED);
        }

        return chain.filter(exchange);
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status){
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
}
