package com.microservice.cliente.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que almacena métricas calculadas de clientes.
 * Actúa como cache para optimizar consultas frecuentes de estadísticas.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Entity
@Table(name = "cliente_metricas", indexes = {
        @Index(name = "idx_fecha_calculo", columnList = "fechaCalculo"),
        @Index(name = "idx_ultima_actualizacion", columnList = "ultimaActualizacion")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ClienteMetricas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "fecha_calculo", nullable = false, unique = true)
    private LocalDate fechaCalculo;

    @Column(name = "total_clientes", nullable = false)
    @Builder.Default
    private Integer totalClientes = 0;

    @Column(name = "promedio_edad", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal promedioEdad = BigDecimal.ZERO;

    @Column(name = "desviacion_estandar_edad", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal desviacionEstandarEdad = BigDecimal.ZERO;

    @Column(name = "edad_minima", nullable = false)
    @Builder.Default
    private Integer edadMinima = 0;

    @Column(name = "edad_maxima", nullable = false)
    @Builder.Default
    private Integer edadMaxima = 0;

    @Column(name = "mediana_edad", nullable = false, precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal medianaEdad = BigDecimal.ZERO;

    @Column(name = "moda_edad")
    private Integer modaEdad;

    @Column(name = "ultima_actualizacion")
    @CreationTimestamp
    private LocalDateTime ultimaActualizacion;

    /**
     * Verifica si las métricas están actualizadas (calculadas hoy).
     * 
     * @return true si las métricas son del día actual
     */
    public boolean estanActualizadas() {
        return this.fechaCalculo != null && this.fechaCalculo.equals(LocalDate.now());
    }

    /**
     * Verifica si las métricas son válidas (tienen datos coherentes).
     * 
     * @return true si las métricas son válidas
     */
    public boolean sonValidas() {
        return this.totalClientes != null && this.totalClientes >= 0
                && this.promedioEdad != null && this.promedioEdad.compareTo(BigDecimal.ZERO) >= 0
                && this.edadMinima != null && this.edadMinima >= 0
                && this.edadMaxima != null && this.edadMaxima >= this.edadMinima;
    }
}