package com.microservice.cliente.service.mapper;

import com.microservice.cliente.model.dto.ClienteRegistroDTO;
import com.microservice.cliente.model.dto.ClienteResponseDTO;
import com.microservice.cliente.model.entity.Cliente;
import org.mapstruct.*;

/**
 * Mapper para convertir entre entidades Cliente y sus DTOs.
 * Utiliza MapStruct para generar automáticamente las implementaciones.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ClienteMapper {

    /**
     * Convierte un ClienteRegistroDTO a entidad Cliente.
     * 
     * @param dto DTO con datos de registro
     * @return Entidad Cliente
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "activo", constant = "true")
    Cliente toEntity(ClienteRegistroDTO dto);

    /**
     * Convierte una entidad Cliente a ClienteResponseDTO.
     * Los campos calculados se establecen por separado en el servicio.
     * 
     * @param entity Entidad Cliente
     * @return DTO de respuesta
     */
    @Mapping(target = "nombreCompleto", expression = "java(entity.getNombreCompleto())")
    @Mapping(target = "fechaEstimadaEsperanzaVida", ignore = true)
    @Mapping(target = "fechaEstimadaVidaSaludable", ignore = true)
    @Mapping(target = "esMayorDeEdad", ignore = true)
    @Mapping(target = "añosDesdeRegistro", ignore = true)
    ClienteResponseDTO toResponseDto(Cliente entity);

    /**
     * Actualiza una entidad Cliente existente con datos de un DTO.
     * 
     * @param dto    DTO con nuevos datos
     * @param entity Entidad a actualizar
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "fechaActualizacion", ignore = true)
    @Mapping(target = "activo", ignore = true)
    void updateEntityFromDto(ClienteRegistroDTO dto, @MappingTarget Cliente entity);
}