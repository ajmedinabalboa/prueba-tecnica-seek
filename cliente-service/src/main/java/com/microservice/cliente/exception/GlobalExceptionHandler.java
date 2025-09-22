package com.microservice.cliente.exception;

import com.microservice.cliente.model.dto.ApiResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Manejador global de excepciones para el microservicio de clientes.
 * Proporciona respuestas consistentes para diferentes tipos de errores.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Maneja errores de validación de campos (@Valid).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDTO<Map<String, String>>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        log.warn("Error de validación: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ApiResponseDTO<Map<String, String>> response = ApiResponseDTO.error(
                "Datos de entrada inválidos",
                "VALIDATION_ERROR",
                errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja errores de validación de constraints.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponseDTO<Map<String, String>>> handleConstraintViolation(
            ConstraintViolationException ex) {

        log.warn("Error de constraint: {}", ex.getMessage());

        Map<String, String> errors = new HashMap<>();
        Set<ConstraintViolation<?>> violations = ex.getConstraintViolations();

        for (ConstraintViolation<?> violation : violations) {
            String propertyPath = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            errors.put(propertyPath, message);
        }

        ApiResponseDTO<Map<String, String>> response = ApiResponseDTO.error(
                "Violación de restricciones",
                "CONSTRAINT_VIOLATION",
                errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja errores de argumentos ilegales.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleIllegalArgument(
            IllegalArgumentException ex) {

        log.warn("Argumento ilegal: {}", ex.getMessage());

        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                ex.getMessage(),
                "INVALID_ARGUMENT");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja errores de tipo de argumento incorrecto.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {

        log.warn("Error de tipo de argumento: {}", ex.getMessage());

        String message = String.format("El parámetro '%s' debe ser de tipo %s",
                ex.getName(), ex.getRequiredType().getSimpleName());

        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                message,
                "TYPE_MISMATCH");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja errores de JSON malformado.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex) {

        log.warn("JSON malformado: {}", ex.getMessage());

        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                "Formato de JSON inválido en el cuerpo de la petición",
                "MALFORMED_JSON");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Maneja errores de acceso denegado.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleAccessDenied(
            AccessDeniedException ex, WebRequest request) {

        log.warn("Acceso denegado a {}: {}", request.getDescription(false), ex.getMessage());

        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                "No tienes permisos para acceder a este recurso",
                "ACCESS_DENIED");

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * Maneja errores de recursos no encontrados.
     */
    @ExceptionHandler(ClienteNotFoundException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleClienteNotFound(
            ClienteNotFoundException ex) {

        log.warn("Cliente no encontrado: {}", ex.getMessage());

        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                ex.getMessage(),
                "CLIENTE_NOT_FOUND");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Maneja errores de negocio específicos.
     */
    @ExceptionHandler(ClienteBusinessException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleClienteBusinessException(
            ClienteBusinessException ex) {

        log.warn("Error de negocio: {}", ex.getMessage());

        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                ex.getMessage(),
                "BUSINESS_ERROR");

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
    }

    /**
     * Maneja cualquier otro error no contemplado.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleGenericException(
            Exception ex, WebRequest request) {

        log.error("Error interno no manejado en {}: {}",
                request.getDescription(false), ex.getMessage(), ex);

        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                "Error interno del servidor. Contacte al administrador.",
                "INTERNAL_SERVER_ERROR");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Maneja errores de runtime específicos del dominio.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponseDTO<Object>> handleRuntimeException(
            RuntimeException ex) {

        log.error("Error de runtime: {}", ex.getMessage());

        // Si es un error conocido, tratar como error de negocio
        if (ex.getMessage().contains("Ya existe") ||
                ex.getMessage().contains("no encontrado") ||
                ex.getMessage().contains("duplicado")) {

            ApiResponseDTO<Object> response = ApiResponseDTO.error(
                    ex.getMessage(),
                    "BUSINESS_ERROR");
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }

        // Error interno genérico
        ApiResponseDTO<Object> response = ApiResponseDTO.error(
                "Error interno del servidor",
                "INTERNAL_SERVER_ERROR");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

/**
 * Excepción personalizada para clientes no encontrados.
 */
class ClienteNotFoundException extends RuntimeException {
    public ClienteNotFoundException(String message) {
        super(message);
    }
}

/**
 * Excepción personalizada para errores de negocio.
 */
class ClienteBusinessException extends RuntimeException {
    public ClienteBusinessException(String message) {
        super(message);
    }
}