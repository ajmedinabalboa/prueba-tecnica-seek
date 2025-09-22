package com.microservice.cliente.repository;

import com.microservice.cliente.model.entity.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Cliente.
 * Incluye consultas personalizadas para análisis estadístico y métricas.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Busca clientes activos con paginación.
     * 
     * @param activo   Estado del cliente
     * @param pageable Información de paginación
     * @return Página de clientes activos
     */
    Page<Cliente> findByActivoOrderByFechaCreacionDesc(Boolean activo, Pageable pageable);

    /**
     * Busca clientes por nombre y apellido (búsqueda parcial, case-insensitive).
     * 
     * @param nombre   Nombre a buscar
     * @param apellido Apellido a buscar
     * @param pageable Información de paginación
     * @return Página de clientes que coincidan con la búsqueda
     */
    @Query("SELECT c FROM Cliente c WHERE " +
            "LOWER(c.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) AND " +
            "LOWER(c.apellido) LIKE LOWER(CONCAT('%', :apellido, '%')) AND " +
            "c.activo = true " +
            "ORDER BY c.fechaCreacion DESC")
    Page<Cliente> findByNombreAndApellidoContainingIgnoreCase(
            @Param("nombre") String nombre,
            @Param("apellido") String apellido,
            Pageable pageable);

    /**
     * Busca clientes por rango de edad.
     * 
     * @param edadMinima Edad mínima (inclusiva)
     * @param edadMaxima Edad máxima (inclusiva)
     * @param pageable   Información de paginación
     * @return Página de clientes en el rango de edad especificado
     */
    Page<Cliente> findByEdadBetweenAndActivoTrueOrderByEdadAsc(
            Integer edadMinima, Integer edadMaxima, Pageable pageable);

    /**
     * Cuenta el total de clientes activos.
     * 
     * @return Número total de clientes activos
     */
    Long countByActivoTrue();

    /**
     * Obtiene el promedio de edad de los clientes activos.
     * 
     * @return Promedio de edad
     */
    @Query("SELECT AVG(c.edad) FROM Cliente c WHERE c.activo = true")
    Optional<BigDecimal> findPromedioEdadClientesActivos();

    /**
     * Obtiene la desviación estándar de las edades de los clientes activos.
     * 
     * @return Desviación estándar de edades
     */
    @Query("SELECT STDDEV(c.edad) FROM Cliente c WHERE c.activo = true")
    Optional<BigDecimal> findDesviacionEstandarEdadClientesActivos();

    /**
     * Obtiene la edad mínima de los clientes activos.
     * 
     * @return Edad mínima
     */
    @Query("SELECT MIN(c.edad) FROM Cliente c WHERE c.activo = true")
    Optional<Integer> findEdadMinimaClientesActivos();

    /**
     * Obtiene la edad máxima de los clientes activos.
     * 
     * @return Edad máxima
     */
    @Query("SELECT MAX(c.edad) FROM Cliente c WHERE c.activo = true")
    Optional<Integer> findEdadMaximaClientesActivos();

    /**
     * Obtiene la mediana de las edades de los clientes activos.
     * NOTA: La consulta SQL previa no es compatible con MySQL. Se recomienda calcular la mediana en el servicio.
     *
     * @return Lista de edades de clientes activos (para calcular la mediana en el servicio)
     */
    @Query("SELECT c.edad FROM Cliente c WHERE c.activo = true ORDER BY c.edad ASC")
    List<Integer> findEdadesClientesActivosOrdenadas();

    /**
     * Obtiene la moda (edad más frecuente) de los clientes activos.
     * Implementación específica para MySQL.
     * 
     * @return Lista de edades más frecuentes
     */
    @Query(value = "SELECT edad FROM clientes WHERE activo = true GROUP BY edad HAVING COUNT(edad) = (SELECT MAX(frecuencia) FROM (SELECT COUNT(edad) AS frecuencia FROM clientes WHERE activo = true GROUP BY edad) AS subquery)", nativeQuery = true)
    List<Integer> findModaEdadClientesActivos();

    /**
     * Cuenta clientes mayores de edad (>= 18 años).
     * 
     * @return Número de clientes mayores de edad
     */
    @Query("SELECT COUNT(c) FROM Cliente c WHERE c.activo = true AND c.edad >= 18")
    Long countClientesMayoresEdad();

    /**
     * Cuenta clientes menores de edad (< 18 años).
     * 
     * @return Número de clientes menores de edad
     */
    @Query("SELECT COUNT(c) FROM Cliente c WHERE c.activo = true AND c.edad < 18")
    Long countClientesMenoresEdad();

    /**
     * Busca clientes registrados en un rango de fechas.
     * 
     * @param fechaInicio Fecha de inicio (inclusiva)
     * @param fechaFin    Fecha de fin (inclusiva)
     * @param pageable    Información de paginación
     * @return Página de clientes registrados en el rango especificado
     */
    @Query("SELECT c FROM Cliente c WHERE " +
            "c.fechaCreacion >= :fechaInicio AND c.fechaCreacion <= :fechaFin AND " +
            "c.activo = true " +
            "ORDER BY c.fechaCreacion DESC")
    Page<Cliente> findByFechaCreacionBetween(
            @Param("fechaInicio") LocalDate fechaInicio,
            @Param("fechaFin") LocalDate fechaFin,
            Pageable pageable);

    /**
     * Verifica si existe un cliente con el mismo nombre, apellido y fecha de
     * nacimiento.
     * Útil para prevenir duplicados.
     * 
     * @param nombre          Nombre del cliente
     * @param apellido        Apellido del cliente
     * @param fechaNacimiento Fecha de nacimiento
     * @return true si existe un cliente con esos datos
     */
    boolean existsByNombreAndApellidoAndFechaNacimientoAndActivoTrue(
            String nombre, String apellido, LocalDate fechaNacimiento);

    /**
     * Obtiene los clientes más jóvenes (menor edad).
     * 
     * @param limit Número máximo de resultados
     * @return Lista de clientes más jóvenes
     */
    @Query("SELECT c FROM Cliente c WHERE c.activo = true " +
            "ORDER BY c.edad ASC, c.fechaCreacion DESC")
    List<Cliente> findClientesMasJovenes(Pageable pageable);

    /**
     * Obtiene los clientes de mayor edad.
     * 
     * @param limit Número máximo de resultados
     * @return Lista de clientes de mayor edad
     */
    @Query("SELECT c FROM Cliente c WHERE c.activo = true " +
            "ORDER BY c.edad DESC, c.fechaCreacion DESC")
    List<Cliente> findClientesMayorEdad(Pageable pageable);
}