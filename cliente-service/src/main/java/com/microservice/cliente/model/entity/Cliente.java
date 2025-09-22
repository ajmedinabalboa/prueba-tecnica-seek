package com.microservice.cliente.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad que representa un cliente en el sistema.
 * Incluye validaciones de negocio y auditoría básica.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Entity
@Table(name = "clientes", indexes = {
        @Index(name = "idx_nombres", columnList = "nombre, apellido"),
        @Index(name = "idx_edad", columnList = "edad"),
        @Index(name = "idx_fecha_nacimiento", columnList = "fechaNacimiento"),
        @Index(name = "idx_activo", columnList = "activo"),
        @Index(name = "idx_fecha_creacion", columnList = "fechaCreacion")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El nombre solo puede contener letras y espacios")
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 100)
    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El apellido solo puede contener letras y espacios")
    private String apellido;

    @Column(name = "edad", nullable = false)
    @NotNull(message = "La edad es obligatoria")
    @Min(value = 0, message = "La edad no puede ser negativa")
    @Max(value = 150, message = "La edad no puede ser mayor a 150 años")
    private Integer edad;

    @Column(name = "fecha_nacimiento", nullable = false)
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual")
    private LocalDate fechaNacimiento;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    @UpdateTimestamp
    private LocalDateTime fechaActualizacion;

    @Column(name = "activo", nullable = false)
    @Builder.Default
    private Boolean activo = true;

    /**
     * Calcula la fecha estimada de esperanza de vida basada en la edad actual.
     * Utiliza un promedio de esperanza de vida configurable.
     * 
     * @param esperanzaVidaPromedio Esperanza de vida promedio en años
     * @return Fecha estimada de esperanza de vida
     */
    public LocalDate calcularFechaEsperanzaVida(int esperanzaVidaPromedio) {
        if (esperanzaVidaPromedio <= 0 || esperanzaVidaPromedio <= this.edad) {
            return null;
        }

        int añosRestantes = esperanzaVidaPromedio - this.edad;
        return LocalDate.now().plusYears(añosRestantes);
    }

    /**
     * Calcula la fecha estimada de esperanza de vida con un factor de vida
     * saludable.
     * 
     * @param esperanzaVidaPromedio Esperanza de vida promedio en años
     * @param factorVidaSaludable   Factor multiplicador para vida saludable (ej:
     *                              1.1 = 10% más)
     * @return Fecha estimada de esperanza de vida ajustada
     */
    public LocalDate calcularFechaEsperanzaVidaSaludable(int esperanzaVidaPromedio, double factorVidaSaludable) {
        if (esperanzaVidaPromedio <= 0 || esperanzaVidaPromedio <= this.edad || factorVidaSaludable <= 0) {
            return null;
        }

        int esperanzaVidaAjustada = (int) (esperanzaVidaPromedio * factorVidaSaludable);
        int añosRestantes = esperanzaVidaAjustada - this.edad;

        if (añosRestantes <= 0) {
            return null;
        }

        return LocalDate.now().plusYears(añosRestantes);
    }

    /**
     * Obtiene el nombre completo del cliente.
     * 
     * @return Nombre completo (nombre + apellido)
     */
    public String getNombreCompleto() {
        return String.format("%s %s", this.nombre, this.apellido);
    }

    /**
     * Valida si el cliente es mayor de edad.
     * 
     * @return true si es mayor de edad (>=18), false en caso contrario
     */
    public boolean esMayorDeEdad() {
        return this.edad != null && this.edad >= 18;
    }

    /**
     * Calcula los años desde la creación del registro.
     * 
     * @return Años transcurridos desde la creación
     */
    public long getAñosDesdeCreacion() {
        if (this.fechaCreacion == null) {
            return 0;
        }
        return java.time.Period.between(
                this.fechaCreacion.toLocalDate(),
                LocalDate.now()).getYears();
    }
}