package com.microservice.seguridad.mapper;

import com.microservice.seguridad.dto.AuthResponseDTO;
import com.microservice.seguridad.dto.RegisterRequestDTO;
import com.microservice.seguridad.dto.UserResponseDTO;
import com.microservice.seguridad.entity.Role;
import com.microservice.seguridad.entity.User;
import org.mapstruct.*;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "enabled", constant = "true")
    @Mapping(target = "accountNonExpired", constant = "true")
    @Mapping(target = "accountNonLocked", constant = "true")
    @Mapping(target = "credentialsNonExpired", constant = "true")
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "roles", ignore = true)
    User toEntity(RegisterRequestDTO registerRequestDTO);

    @Mapping(source = "roles", target = "roles", qualifiedByName = "mapRolesToDTO")
    UserResponseDTO toResponseDTO(User user);

    @Mapping(source = "roles", target = "roles", qualifiedByName = "mapRolesToStringSet")
    AuthResponseDTO.UserDTO toUserDTO(User user);

    @Named("mapRolesToDTO")
    default Set<UserResponseDTO.RoleDTO> mapRolesToDTO(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(role -> UserResponseDTO.RoleDTO.builder()
                        .id(role.getId())
                        .name(role.getName().name())
                        .description(role.getDescription())
                        .build())
                .collect(Collectors.toSet());
    }

    @Named("mapRolesToStringSet")
    default Set<String> mapRolesToStringSet(Set<Role> roles) {
        if (roles == null) return null;
        return roles.stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet());
    }
}