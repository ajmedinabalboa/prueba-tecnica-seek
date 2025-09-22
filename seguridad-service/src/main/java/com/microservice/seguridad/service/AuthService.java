package com.microservice.seguridad.service;

import com.microservice.seguridad.dto.AuthResponseDTO;
import com.microservice.seguridad.dto.LoginRequestDTO;
import com.microservice.seguridad.dto.RegisterRequestDTO;
import com.microservice.seguridad.dto.UserResponseDTO;
import com.microservice.seguridad.entity.User;
import com.microservice.seguridad.exception.InvalidCredentialsException;
import com.microservice.seguridad.mapper.UserMapper;
import com.microservice.seguridad.service.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    public AuthResponseDTO authenticate(LoginRequestDTO loginRequest) {
        log.info("Intentando autenticar usuario: {}", loginRequest.getUsername());

        try {
            // Autenticar usando Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            User user = (User) authentication.getPrincipal();

            // Generar tokens JWT
            String accessToken = jwtService.generateToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            log.info("Usuario autenticado exitosamente: {}", user.getUsername());

            // Usar Builder Pattern para construir la respuesta
            return AuthResponseDTO.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getExpirationTime())
                    .user(userMapper.toUserDTO(user))
                    .build();

        } catch (BadCredentialsException e) {
            log.error("Credenciales inválidas para usuario: {}", loginRequest.getUsername());
            throw new InvalidCredentialsException("Credenciales inválidas");
        }
    }

    public UserResponseDTO register(RegisterRequestDTO registerRequest) {
        log.info("Registrando nuevo usuario: {}", registerRequest.getUsername());
        return userService.createUser(registerRequest);
    }

    public AuthResponseDTO refreshToken(String refreshToken) {
        log.info("Intentando refrescar token");

        String username = jwtService.extractUsername(refreshToken);
        User user = userService.findByUsername(username);

        if (jwtService.isTokenValid(refreshToken, user)) {
            String newAccessToken = jwtService.generateToken(user);

            return AuthResponseDTO.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(jwtService.getExpirationTime())
                    .user(userMapper.toUserDTO(user))
                    .build();
        } else {
            throw new InvalidCredentialsException("Token de refresco inválido o expirado");
        }
    }
}