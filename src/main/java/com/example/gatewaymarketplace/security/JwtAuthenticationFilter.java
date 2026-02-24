package com.example.gatewaymarketplace.security;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Allow auth endpoints without token
        if (path.startsWith("/api/auth/")) {
            return chain.filter(exchange);
        }

        String token = getJwtFromRequest(request);

        if (!StringUtils.hasText(token)) {
            return onError(exchange, "Missing authorization token", HttpStatus.UNAUTHORIZED);
        }

        if (!jwtTokenProvider.validateToken(token)) {
            return onError(exchange, "Invalid or expired token", HttpStatus.UNAUTHORIZED);
        }

        String role = jwtTokenProvider.extractRole(token);
        String userId = jwtTokenProvider.extractUserId(token);

        ServerHttpRequest modifiedRequest = request.mutate()
                .headers(h -> {
                    h.remove("X-User-Role");
                    h.remove("X-User-Id");
                })
                .header("X-User-Role", role)
                .header("X-User-Id", userId)
                .build();


        return chain.filter(exchange.mutate().request(modifiedRequest).build());
    }

    private String getJwtFromRequest(ServerHttpRequest request) {
        String bearerToken = request.getHeaders().getFirst("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add("Content-Type", "application/json");
        String body = String.format("{\"error\": \"%s\", \"message\": \"%s\"}", status.getReasonPhrase(), message);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes())));
    }

    @Override
    public int getOrder() {
        return -100; // High priority filter
    }
}
