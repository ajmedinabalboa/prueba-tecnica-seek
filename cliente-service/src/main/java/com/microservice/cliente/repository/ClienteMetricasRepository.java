package com.microservice.cliente.repository;

import com.microservice.cliente.model.entity.ClienteMetricas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Repositorio para la entidad ClienteMetricas.
 * Maneja el cache de métricas calculadas.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Repository
public interface ClienteMetricasRepository extends JpaRepository<ClienteMetricas, Long> {

    /**
     * Busca las métricas de una fecha específica.
     * 
     * @param fechaCalculo Fecha de cálculo de las métricas
     * @return Optional con las métricas si existen
     */
    Optional<ClienteMetricas> findByFechaCalculo(LocalDate fechaCalculo);

    /**
     * Busca las métricas más recientes.
     * 
     * @return Optional con las métricas más recientes
     */
    @Query("SELECT cm FROM ClienteMetricas cm ORDER BY cm.fechaCalculo DESC LIMIT 1")
    Optional<ClienteMetricas> findMostRecent();

    /**
     * Verifica si existen métricas para la fecha actual.
     * 
     * @return true si existen métricas para hoy
     */
    boolean existsByFechaCalculo(LocalDate fechaCalculo);

    /**
     * Elimina métricas anteriores a una fecha específica.
     * Útil para limpiar datos antiguos.
     * 
     * @param fechaLimite Fecha límite para eliminar
     */
    void deleteByFechaCalculoBefore(LocalDate fechaLimite);
}