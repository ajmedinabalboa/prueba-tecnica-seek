package com.microservice.gateway.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Controlador para aggregar documentación OpenAPI de microservicios
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class OpenApiController {

    private final WebClient webClient;

    @Value("${microservices.seguridad-service.api-docs}")
    private String seguridadServiceApiDocs;

    /**
     * Endpoint para obtener la documentación agregada del microservicio de
     * seguridad
     */
    @GetMapping("/seguridad/v3/api-docs")
    public Mono<ResponseEntity<String>> getSeguridadServiceApiDocs() {
        log.info("Fetching API docs from: {}", seguridadServiceApiDocs);

        return webClient.get()
                .uri(seguridadServiceApiDocs)
                .retrieve()
                .bodyToMono(String.class)
                .map(ResponseEntity::ok)
                .doOnError(error -> log.error("Error fetching API docs from seguridad-service: {}", error.getMessage()))
                .onErrorReturn(ResponseEntity.status(503).body("{"
                        + "\"error\": \"Service Unavailable\","
                        + "\"message\": \"Cannot fetch API documentation from seguridad-service\","
                        + "\"service\": \"seguridad-service\""
                        + "}"));
    }

    /**
     * Endpoint de health check para el gateway
     */
    @GetMapping("/health")
    public Mono<ResponseEntity<String>> health() {
        return Mono.just(ResponseEntity.ok("{"
                + "\"status\": \"UP\","
                + "\"service\": \"api-gateway\","
                + "\"timestamp\": \"" + java.time.Instant.now() + "\""
                + "}"));
    }
}