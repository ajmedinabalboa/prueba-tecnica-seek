package com.microservice.cliente.service.mapper;

import com.microservice.cliente.model.dto.ClienteRegistroDTO;
import com.microservice.cliente.model.dto.ClienteResponseDTO;
import com.microservice.cliente.model.entity.Cliente;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-09-21T22:13:54-0400",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.6 (BellSoft)"
)
@Component
public class ClienteMapperImpl implements ClienteMapper {

    @Override
    public Cliente toEntity(ClienteRegistroDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Cliente.ClienteBuilder cliente = Cliente.builder();

        cliente.nombre( dto.getNombre() );
        cliente.apellido( dto.getApellido() );
        cliente.edad( dto.getEdad() );
        cliente.fechaNacimiento( dto.getFechaNacimiento() );

        cliente.activo( true );

        return cliente.build();
    }

    @Override
    public ClienteResponseDTO toResponseDto(Cliente entity) {
        if ( entity == null ) {
            return null;
        }

        ClienteResponseDTO.ClienteResponseDTOBuilder clienteResponseDTO = ClienteResponseDTO.builder();

        clienteResponseDTO.id( entity.getId() );
        clienteResponseDTO.nombre( entity.getNombre() );
        clienteResponseDTO.apellido( entity.getApellido() );
        clienteResponseDTO.edad( entity.getEdad() );
        clienteResponseDTO.fechaNacimiento( entity.getFechaNacimiento() );
        clienteResponseDTO.fechaCreacion( entity.getFechaCreacion() );
        clienteResponseDTO.activo( entity.getActivo() );

        clienteResponseDTO.nombreCompleto( entity.getNombreCompleto() );

        return clienteResponseDTO.build();
    }

    @Override
    public void updateEntityFromDto(ClienteRegistroDTO dto, Cliente entity) {
        if ( dto == null ) {
            return;
        }

        if ( dto.getNombre() != null ) {
            entity.setNombre( dto.getNombre() );
        }
        if ( dto.getApellido() != null ) {
            entity.setApellido( dto.getApellido() );
        }
        if ( dto.getEdad() != null ) {
            entity.setEdad( dto.getEdad() );
        }
        if ( dto.getFechaNacimiento() != null ) {
            entity.setFechaNacimiento( dto.getFechaNacimiento() );
        }
    }
}
