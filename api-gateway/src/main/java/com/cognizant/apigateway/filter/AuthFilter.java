package com.cognizant.apigateway.filter;
import com.cognizant.apigateway.util.JwtUtil;
import jakarta.ws.rs.core.HttpHeaders;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import org.springframework.core.Ordered;
@Component
@Slf4j
public class AuthFilter implements GlobalFilter, Ordered {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        if (HttpMethod.OPTIONS.equals(exchange.getRequest().getMethod()) || path.startsWith("/auth")) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        // Case 1: Missing Header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange, "Unauthorized: valid JWT token is required.");
        }

        String token = authHeader.substring(7);

        // Case 2: Invalid Token (The logic you were looking for)
        String invalidReason = jwtUtil.getInvalidReason(token);
        if (invalidReason != null) {
            LOGGER.info("Token validation failed: {}", invalidReason);
            return onError(exchange, invalidReason);
        }

        // Success Path
        String username = jwtUtil.extractEmail(token);
        String role = jwtUtil.extractRole(token).get(0);

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .header("X-User-Name", username)
                        .header("X-User-Role", role)
                        .build())
                .build();

        return chain.filter(mutatedExchange);
    }

    // Helper method to write the JSON response body in a Reactive way
    private Mono<Void> onError(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        String body = String.format(
                "{\"status\": 401, \"message\": \"%s\", \"timestamp\": %d}",
                message, System.currentTimeMillis()
        );

        byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        org.springframework.core.io.buffer.DataBuffer buffer =
                exchange.getResponse().bufferFactory().wrap(bytes);

        return exchange.getResponse().writeWith(reactor.core.publisher.Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
