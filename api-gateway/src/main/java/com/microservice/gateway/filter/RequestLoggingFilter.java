package com.microservice.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Filtro global para logging de requests
 * 
 * Registra cada petición que pasa por el API Gateway con:
 * - Método HTTP
 * - URL completa
 * - Timestamp
 * - Headers importantes
 */
@Component
@Slf4j
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);

        // Log de la petición entrante
        log.info("🚀 [{}] {} {} - Path: {} | Query: {} | Remote: {}",
                timestamp,
                request.getMethod(),
                request.getURI(),
                request.getPath().value(),
                request.getQueryParams(),
                request.getRemoteAddress());

        // Log de headers importantes
        String userAgent = request.getHeaders().getFirst("User-Agent");
        String contentType = request.getHeaders().getFirst("Content-Type");
        String authorization = request.getHeaders().getFirst("Authorization");

        if (userAgent != null) {
            log.debug("📱 User-Agent: {}", userAgent);
        }
        if (contentType != null) {
            log.debug("📄 Content-Type: {}", contentType);
        }
        if (authorization != null) {
            log.debug("🔐 Authorization: {}", authorization.startsWith("Bearer ") ? "Bearer [TOKEN]" : authorization);
        }

        // Continuar con el filtro chain y log de respuesta
        return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    String responseTimestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
                    int statusCode = exchange.getResponse().getStatusCode() != null
                            ? exchange.getResponse().getStatusCode().value()
                            : 0;

                    log.info("✅ [{}] Response: {} - {} {}",
                            responseTimestamp,
                            statusCode,
                            request.getMethod(),
                            request.getPath().value());
                })
                .doOnError(throwable -> {
                    String errorTimestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
                    log.error("❌ [{}] Error: {} - {} {} | Error: {}",
                            errorTimestamp,
                            "ERROR",
                            request.getMethod(),
                            request.getPath().value(),
                            throwable.getMessage());
                });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}