package com.microservice.seguridad.controller;

import com.microservice.seguridad.dto.ApiResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@Tag(name = "Administración", description = "Endpoints exclusivos para administradores del sistema")
@SecurityRequirement(name = "Bearer Authentication")
public class AdminController {

    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard de administrador", description = "Acceso al panel de control del administrador")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acceso autorizado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<String>> getDashboard() {
        log.info("Acceso al dashboard de administrador");

        ApiResponseDTO<String> response = ApiResponseDTO.success(
                "Dashboard de administrador",
                "Acceso autorizado al área de administración");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    @Operation(summary = "Listar usuarios", description = "Obtiene la lista de todos los usuarios del sistema (solo administradores)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol ADMINISTRADOR", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<String>> getAllUsers() {
        log.info("Obteniendo lista de todos los usuarios (solo admin)");

        ApiResponseDTO<String> response = ApiResponseDTO.success(
                "Lista de usuarios disponible",
                "Endpoint para administradores - lista de usuarios");

        return ResponseEntity.ok(response);
    }
}