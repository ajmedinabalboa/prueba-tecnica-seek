package com.microservice.cliente.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO para mostrar métricas y análisis estadístico de clientes.
 * Incluye promedio, desviación estándar y otros indicadores clave.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Métricas y análisis estadístico de los clientes registrados")
public class ClienteMetricasDTO {

    @Schema(description = "Número total de clientes activos", example = "150")
    private Integer totalClientes;

    @Schema(description = "Promedio de edad de todos los clientes", example = "32.50")
    private BigDecimal promedioEdad;

    @Schema(description = "Desviación estándar de las edades", example = "8.75")
    private BigDecimal desviacionEstandarEdad;

    @Schema(description = "Edad mínima registrada", example = "18")
    private Integer edadMinima;

    @Schema(description = "Edad máxima registrada", example = "85")
    private Integer edadMaxima;

    @Schema(description = "Mediana de las edades", example = "31.00")
    private BigDecimal medianaEdad;

    @Schema(description = "Moda de las edades (edad más frecuente)", example = "25")
    private Integer modaEdad;

    @Schema(description = "Rango de edades (máxima - mínima)", example = "67")
    private Integer rangoEdades;

    @Schema(description = "Porcentaje de clientes mayores de edad", example = "95.33")
    private BigDecimal porcentajeMayoresEdad;

    @Schema(description = "Número de clientes menores de edad", example = "7")
    private Integer clientesMenoresEdad;

    @Schema(description = "Número de clientes mayores de edad", example = "143")
    private Integer clientesMayoresEdad;

    @Schema(description = "Fecha y hora del último cálculo de métricas", example = "2025-09-21T14:30:00")
    private LocalDateTime ultimaActualizacion;

    @Schema(description = "Tiempo transcurrido desde la última actualización en minutos", example = "15")
    private Long minutosDesdeActualizacion;

    @Schema(description = "Indicador de si las métricas están actualizadas", example = "true")
    private Boolean metricsActualizadas;
}