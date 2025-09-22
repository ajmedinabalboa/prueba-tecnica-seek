package com.microservice.cliente.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para mostrar información completa de un cliente.
 * Incluye campos calculados como fechas estimadas de eventos futuros.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Información completa de un cliente con datos calculados")
public class ClienteResponseDTO {

    @Schema(description = "Identificador único del cliente", example = "1")
    private Long id;

    @Schema(description = "Nombre del cliente", example = "Juan")
    private String nombre;

    @Schema(description = "Apellido del cliente", example = "Pérez")
    private String apellido;

    @Schema(description = "Nombre completo del cliente", example = "Juan Pérez")
    private String nombreCompleto;

    @Schema(description = "Edad del cliente en años", example = "25")
    private Integer edad;

    @Schema(description = "Fecha de nacimiento del cliente", example = "1999-03-15")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;

    @Schema(description = "Fecha de registro del cliente en el sistema", example = "2025-09-21T10:30:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Fecha estimada de esperanza de vida", example = "2074-09-21")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fechaEstimadaEsperanzaVida;

    @Schema(description = "Fecha estimada de esperanza de vida saludable", example = "2077-06-15")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fechaEstimadaVidaSaludable;

    @Schema(description = "Indica si el cliente es mayor de edad", example = "true")
    private Boolean esMayorDeEdad;

    @Schema(description = "Años transcurridos desde el registro", example = "2")
    private Long añosDesdeRegistro;

    @Schema(description = "Estado activo del cliente", example = "true")
    private Boolean activo;
}