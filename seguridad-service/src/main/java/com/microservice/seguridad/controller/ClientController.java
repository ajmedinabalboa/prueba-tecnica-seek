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
@RequestMapping("/client")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('CLIENTE')")
@Tag(name = "Cliente", description = "Endpoints exclusivos para clientes del sistema")
@SecurityRequirement(name = "Bearer Authentication")
public class ClientController {

    @GetMapping("/dashboard")
    @Operation(
            summary = "Dashboard de cliente",
            description = "Acceso al panel de control del cliente"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Acceso autorizado",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol CLIENTE",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<String>> getDashboard() {
        log.info("Acceso al dashboard de cliente");

        ApiResponseDTO<String> response = ApiResponseDTO.success(
                "Dashboard de cliente",
                "Acceso autorizado al área de cliente"
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    @Operation(
            summary = "Perfil de cliente",
            description = "Obtiene información específica del perfil de cliente"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Información obtenida exitosamente",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "403", description = "Acceso denegado - Se requiere rol CLIENTE",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<String>> getClientProfile() {
        log.info("Obteniendo información de perfil de cliente");

        ApiResponseDTO<String> response = ApiResponseDTO.success(
                "Perfil de cliente disponible",
                "Endpoint para clientes - información de perfil"
        );

        return ResponseEntity.ok(response);
    }
}