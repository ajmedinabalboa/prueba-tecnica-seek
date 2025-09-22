package com.microservice.cliente.config.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservice.cliente.model.dto.ApiResponseDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Punto de entrada para manejar errores de autenticación.
 * Se ejecuta cuando una petición no autenticada intenta acceder a un recurso
 * protegido.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Component
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException, ServletException {

        log.warn("Acceso no autorizado a: {} - {}", request.getRequestURI(), authException.getMessage());

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        ApiResponseDTO<?> errorResponse = ApiResponseDTO.error(
                "Acceso no autorizado. Se requiere autenticación válida.",
                "UNAUTHORIZED_ACCESS");

        response.getOutputStream().println(objectMapper.writeValueAsString(errorResponse));
    }
}