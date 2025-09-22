package com.microservice.seguridad.mapper;

import com.microservice.seguridad.dto.AuthResponseDTO;
import com.microservice.seguridad.dto.RegisterRequestDTO;
import com.microservice.seguridad.dto.UserResponseDTO;
import com.microservice.seguridad.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-09-21T22:14:05-0400",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.6 (BellSoft)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public User toEntity(RegisterRequestDTO registerRequestDTO) {
        if ( registerRequestDTO == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.username( registerRequestDTO.getUsername() );
        user.email( registerRequestDTO.getEmail() );
        user.firstName( registerRequestDTO.getFirstName() );
        user.lastName( registerRequestDTO.getLastName() );

        user.enabled( true );
        user.accountNonExpired( true );
        user.accountNonLocked( true );
        user.credentialsNonExpired( true );
        user.createdAt( java.time.LocalDateTime.now() );

        return user.build();
    }

    @Override
    public UserResponseDTO toResponseDTO(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponseDTO.UserResponseDTOBuilder userResponseDTO = UserResponseDTO.builder();

        userResponseDTO.roles( mapRolesToDTO( user.getRoles() ) );
        userResponseDTO.id( user.getId() );
        userResponseDTO.username( user.getUsername() );
        userResponseDTO.email( user.getEmail() );
        userResponseDTO.firstName( user.getFirstName() );
        userResponseDTO.lastName( user.getLastName() );
        userResponseDTO.enabled( user.getEnabled() );
        userResponseDTO.createdAt( user.getCreatedAt() );
        userResponseDTO.updatedAt( user.getUpdatedAt() );

        return userResponseDTO.build();
    }

    @Override
    public AuthResponseDTO.UserDTO toUserDTO(User user) {
        if ( user == null ) {
            return null;
        }

        AuthResponseDTO.UserDTO.UserDTOBuilder userDTO = AuthResponseDTO.UserDTO.builder();

        userDTO.roles( mapRolesToStringSet( user.getRoles() ) );
        userDTO.id( user.getId() );
        userDTO.username( user.getUsername() );
        userDTO.email( user.getEmail() );
        userDTO.firstName( user.getFirstName() );
        userDTO.lastName( user.getLastName() );

        return userDTO.build();
    }
}
