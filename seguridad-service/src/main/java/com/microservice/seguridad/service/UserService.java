package com.microservice.seguridad.service;

import com.microservice.seguridad.dto.RegisterRequestDTO;
import com.microservice.seguridad.dto.UserResponseDTO;
import com.microservice.seguridad.entity.Role;
import com.microservice.seguridad.entity.User;
import com.microservice.seguridad.exception.RoleNotFoundException;
import com.microservice.seguridad.exception.UserAlreadyExistsException;
import com.microservice.seguridad.exception.UserNotFoundException;
import com.microservice.seguridad.mapper.UserMapper;
import com.microservice.seguridad.repository.RoleRepository;
import com.microservice.seguridad.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDTO createUser(RegisterRequestDTO registerRequestDTO) {
        log.info("Creando nuevo usuario: {}", registerRequestDTO.getUsername());

        // Validar que el usuario no exista
        if (userRepository.existsByUsername(registerRequestDTO.getUsername())) {
            throw new UserAlreadyExistsException("El nombre de usuario ya existe: " + registerRequestDTO.getUsername());
        }

        if (userRepository.existsByEmail(registerRequestDTO.getEmail())) {
            throw new UserAlreadyExistsException("El email ya está registrado: " + registerRequestDTO.getEmail());
        }

        // Crear usuario usando el patrón Builder
        User user = User.builder()
                .username(registerRequestDTO.getUsername())
                .email(registerRequestDTO.getEmail())
                .password(passwordEncoder.encode(registerRequestDTO.getPassword()))
                .firstName(registerRequestDTO.getFirstName())
                .lastName(registerRequestDTO.getLastName())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();

        // Asignar roles usando Strategy Pattern
        Set<Role> roles = assignRoles(registerRequestDTO.getRoles());
        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        log.info("Usuario creado exitosamente: {}", savedUser.getUsername());

        return userMapper.toResponseDTO(savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserByUsername(String username) {
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado: " + username));

        return userMapper.toResponseDTO(user);
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado: " + username));
    }

    // Strategy Pattern para asignación de roles
    private Set<Role> assignRoles(Set<String> roleNames) {
        Set<Role> roles = new HashSet<>();

        if (roleNames == null || roleNames.isEmpty()) {
            // Por defecto asignar rol CLIENTE
            Role clientRole = roleRepository.findByName(Role.RoleName.CLIENTE)
                    .orElseThrow(() -> new RoleNotFoundException("Rol no encontrado: CLIENTE"));
            roles.add(clientRole);
        } else {
            for (String roleName : roleNames) {
                try {
                    Role.RoleName roleEnum = Role.RoleName.valueOf(roleName.toUpperCase());
                    Role role = roleRepository.findByName(roleEnum)
                            .orElseThrow(() -> new RoleNotFoundException("Rol no encontrado: " + roleName));
                    roles.add(role);
                } catch (IllegalArgumentException e) {
                    throw new RoleNotFoundException("Rol inválido: " + roleName);
                }
            }
        }

        return roles;
    }
}