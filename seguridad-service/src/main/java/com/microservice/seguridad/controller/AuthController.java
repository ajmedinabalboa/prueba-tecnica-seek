package com.microservice.seguridad.controller;

import com.microservice.seguridad.dto.*;
import com.microservice.seguridad.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Autenticación", description = "Endpoints para autenticación y gestión de tokens JWT")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica un usuario con username y password, retorna tokens JWT", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Credenciales de usuario", required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginRequestDTO.class), examples = @ExampleObject(name = "Ejemplo de login", value = """
            {
              "username": "admin",
              "password": "admin123"
            }
            """))))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login exitoso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Credenciales inválidas", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<AuthResponseDTO>> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        log.info("Solicitud de login para usuario: {}", loginRequest.getUsername());

        AuthResponseDTO authResponse = authService.authenticate(loginRequest);

        ApiResponseDTO<AuthResponseDTO> response = ApiResponseDTO.success(
                authResponse,
                "Login exitoso");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar usuario", description = "Registra un nuevo usuario en el sistema", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos del nuevo usuario", required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = RegisterRequestDTO.class), examples = @ExampleObject(name = "Ejemplo de registro", value = """
            {
              "username": "nuevoUsuario",
              "email": "nuevo@email.com",
              "password": "password123",
              "firstName": "Nombre",
              "lastName": "Apellido",
              "roles": ["CLIENTE"]
            }
            """))))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario registrado exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<UserResponseDTO>> register(
            @Valid @RequestBody RegisterRequestDTO registerRequest) {
        log.info("Solicitud de registro para usuario: {}", registerRequest.getUsername());

        UserResponseDTO userResponse = authService.register(registerRequest);

        ApiResponseDTO<UserResponseDTO> response = ApiResponseDTO.success(
                userResponse,
                "Usuario registrado exitosamente");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar token", description = "Renueva el token de acceso usando el refresh token", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Refresh token", required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = RefreshTokenRequestDTO.class))))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token renovado exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Refresh token inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<AuthResponseDTO>> refreshToken(
            @RequestBody RefreshTokenRequestDTO refreshTokenRequest) {
        log.info("Solicitud de refresh token");

        AuthResponseDTO authResponse = authService.refreshToken(refreshTokenRequest.getRefreshToken());

        ApiResponseDTO<AuthResponseDTO> response = ApiResponseDTO.success(
                authResponse,
                "Token renovado exitosamente");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/validate")
    @Operation(summary = "Validar token", description = "Valida si un token JWT es válido y no ha expirado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token válido", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Token inválido o expirado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<String>> validateToken(@RequestHeader("Authorization") String token) {
        log.info("Validando token");

        // El filtro JWT ya valida el token, si llega aquí es válido
        ApiResponseDTO<String> response = ApiResponseDTO.success(
                "Token válido",
                "Token validado correctamente");

        return ResponseEntity.ok(response);
    }
}