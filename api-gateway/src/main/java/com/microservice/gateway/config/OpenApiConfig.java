package com.microservice.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para el API Gateway
 * 
 * Configura la documentación unificada que incluye todos los microservicios
 */
@Configuration
public class OpenApiConfig {

    @Value("${microservices.seguridad-service.url}")
    private String seguridadServiceUrl;

    /**
     * Configuración del WebClient para consumir documentación de otros
     * microservicios
     */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }

    /**
     * Configuración principal de OpenAPI para el Gateway
     */
    @Bean
    public OpenAPI apiGatewayOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gateway - Microservicios")
                        .description("Gateway unificado para todos los microservicios del sistema")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .email("dev@microservices.com")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("API Gateway - Servidor Local"),
                        new Server()
                                .url(seguridadServiceUrl)
                                .description("Seguridad Service - Directo")));
    }
}