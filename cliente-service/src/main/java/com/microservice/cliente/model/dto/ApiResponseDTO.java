package com.microservice.cliente.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO estándar para todas las respuestas de la API.
 * Proporciona una estructura consistente para las respuestas HTTP.
 * 
 * @param <T> Tipo de datos contenidos en la respuesta
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Respuesta estándar de la API")
public class ApiResponseDTO<T> {

    @Schema(description = "Indica si la operación fue exitosa", example = "true")
    @Builder.Default
    private Boolean success = true;

    @Schema(description = "Mensaje descriptivo de la respuesta", example = "Operación completada exitosamente")
    private String message;

    @Schema(description = "Datos de la respuesta")
    private T data;

    @Schema(description = "Timestamp de la respuesta", example = "2025-09-21T14:30:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    @Schema(description = "Código de error (solo en caso de error)", example = "VALIDATION_ERROR")
    private String errorCode;

    @Schema(description = "Detalles adicionales del error")
    private Object errorDetails;

    /**
     * Crea una respuesta exitosa con datos.
     * 
     * @param data    Datos a incluir en la respuesta
     * @param message Mensaje de éxito
     * @param <T>     Tipo de datos
     * @return Respuesta exitosa
     */
    public static <T> ApiResponseDTO<T> success(T data, String message) {
        return ApiResponseDTO.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Crea una respuesta exitosa solo con mensaje.
     * 
     * @param message Mensaje de éxito
     * @param <T>     Tipo de datos
     * @return Respuesta exitosa sin datos
     */
    public static <T> ApiResponseDTO<T> success(String message) {
        return ApiResponseDTO.<T>builder()
                .success(true)
                .message(message)
                .build();
    }

    /**
     * Crea una respuesta de error.
     * 
     * @param message   Mensaje de error
     * @param errorCode Código de error
     * @param <T>       Tipo de datos
     * @return Respuesta de error
     */
    public static <T> ApiResponseDTO<T> error(String message, String errorCode) {
        return ApiResponseDTO.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .build();
    }

    /**
     * Crea una respuesta de error con detalles adicionales.
     * 
     * @param message      Mensaje de error
     * @param errorCode    Código de error
     * @param errorDetails Detalles del error
     * @param <T>          Tipo de datos
     * @return Respuesta de error con detalles
     */
    public static <T> ApiResponseDTO<T> error(String message, String errorCode, Object errorDetails) {
        return ApiResponseDTO.<T>builder()
                .success(false)
                .message(message)
                .errorCode(errorCode)
                .errorDetails(errorDetails)
                .build();
    }
}