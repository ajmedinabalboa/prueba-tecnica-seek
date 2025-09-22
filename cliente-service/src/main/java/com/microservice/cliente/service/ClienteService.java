package com.microservice.cliente.service;

import com.microservice.cliente.model.dto.ClienteMetricasDTO;
import com.microservice.cliente.model.dto.ClienteRegistroDTO;
import com.microservice.cliente.model.dto.ClienteResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Interfaz del servicio de gestión de clientes.
 * Define los contratos para las operaciones de negocio.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
public interface ClienteService {

    /**
     * Registra un nuevo cliente en el sistema.
     * Valida que no exista un cliente duplicado con los mismos datos.
     * 
     * @param clienteRegistroDTO Datos del cliente a registrar
     * @return Información del cliente registrado
     * @throws IllegalArgumentException Si los datos son inválidos
     * @throws RuntimeException         Si ya existe un cliente con los mismos datos
     */
    ClienteResponseDTO registrarCliente(ClienteRegistroDTO clienteRegistroDTO);

    /**
     * Obtiene todos los clientes activos con paginación.
     * 
     * @param pageable Información de paginación y ordenamiento
     * @return Página con la lista de clientes
     */
    Page<ClienteResponseDTO> obtenerClientes(Pageable pageable);

    /**
     * Busca un cliente por su ID.
     * 
     * @param id Identificador del cliente
     * @return Información del cliente encontrado
     * @throws RuntimeException Si el cliente no existe
     */
    ClienteResponseDTO obtenerClientePorId(Long id);

    /**
     * Busca clientes por nombre y apellido (búsqueda parcial).
     * 
     * @param nombre   Nombre a buscar (búsqueda parcial)
     * @param apellido Apellido a buscar (búsqueda parcial)
     * @param pageable Información de paginación
     * @return Página con los clientes encontrados
     */
    Page<ClienteResponseDTO> buscarClientesPorNombre(String nombre, String apellido, Pageable pageable);

    /**
     * Busca clientes por rango de edad.
     * 
     * @param edadMinima Edad mínima (inclusiva)
     * @param edadMaxima Edad máxima (inclusiva)
     * @param pageable   Información de paginación
     * @return Página con los clientes en el rango de edad
     */
    Page<ClienteResponseDTO> buscarClientesPorEdad(Integer edadMinima, Integer edadMaxima, Pageable pageable);

    /**
     * Obtiene métricas y análisis estadístico de los clientes.
     * Incluye promedio de edad, desviación estándar, mediana, moda, etc.
     * 
     * @param recalcular Si true, recalcula las métricas. Si false, usa cache si
     *                   disponible.
     * @return DTO con las métricas calculadas
     */
    ClienteMetricasDTO obtenerMetricasClientes(boolean recalcular);

    /**
     * Actualiza la información de un cliente existente.
     * 
     * @param id                 Identificador del cliente
     * @param clienteRegistroDTO Nuevos datos del cliente
     * @return Información del cliente actualizado
     * @throws RuntimeException Si el cliente no existe
     */
    ClienteResponseDTO actualizarCliente(Long id, ClienteRegistroDTO clienteRegistroDTO);

    /**
     * Desactiva un cliente (eliminación lógica).
     * 
     * @param id Identificador del cliente
     * @throws RuntimeException Si el cliente no existe
     */
    void desactivarCliente(Long id);

    /**
     * Obtiene los clientes más jóvenes del sistema.
     * 
     * @param limite Número máximo de clientes a retornar
     * @return Lista de clientes más jóvenes
     */
    Page<ClienteResponseDTO> obtenerClientesMasJovenes(int limite);

    /**
     * Obtiene los clientes de mayor edad del sistema.
     * 
     * @param limite Número máximo de clientes a retornar
     * @return Lista de clientes de mayor edad
     */
    Page<ClienteResponseDTO> obtenerClientesMayorEdad(int limite);
}