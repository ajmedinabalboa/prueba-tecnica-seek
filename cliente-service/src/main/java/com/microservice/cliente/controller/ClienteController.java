package com.microservice.cliente.controller;

import com.microservice.cliente.model.dto.ApiResponseDTO;
import com.microservice.cliente.model.dto.ClienteMetricasDTO;
import com.microservice.cliente.model.dto.ClienteRegistroDTO;
import com.microservice.cliente.model.dto.ClienteResponseDTO;
import com.microservice.cliente.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión de clientes.
 * Expone endpoints para registro, consulta y análisis de datos de clientes.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
@Validated
@Slf4j
@Tag(name = "Gestión de Clientes", description = "API para registro, consulta y análisis de datos de clientes")
@SecurityRequirement(name = "Bearer Authentication")
public class ClienteController {

    private final ClienteService clienteService;

    @Operation(summary = "Registrar nuevo cliente", description = "Crea un nuevo cliente en el sistema con validaciones de negocio", tags = {
            "Gestión de Clientes" })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente registrado exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "422", description = "Error de negocio - Cliente duplicado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('CLIENTE')")
    public ResponseEntity<ApiResponseDTO<ClienteResponseDTO>> registrarCliente(
            @Valid @RequestBody ClienteRegistroDTO clienteRegistroDTO) {

        log.info("Solicitud de registro de cliente: {} {}",
                clienteRegistroDTO.getNombre(), clienteRegistroDTO.getApellido());

        try {
            ClienteResponseDTO cliente = clienteService.registrarCliente(clienteRegistroDTO);

            ApiResponseDTO<ClienteResponseDTO> response = ApiResponseDTO.<ClienteResponseDTO>builder()
                    .success(true)
                    .message("Cliente registrado exitosamente")
                    .data(cliente)
                    .build();

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            log.warn("Error de validación en registro de cliente: {}", e.getMessage());

            ApiResponseDTO<ClienteResponseDTO> response = ApiResponseDTO.<ClienteResponseDTO>builder()
                    .success(false)
                    .message("Datos de entrada inválidos: " + e.getMessage())
                    .build();

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

        } catch (RuntimeException e) {
            log.error("Error de negocio en registro de cliente: {}", e.getMessage());

            ApiResponseDTO<ClienteResponseDTO> response = ApiResponseDTO.<ClienteResponseDTO>builder()
                    .success(false)
                    .message(e.getMessage())
                    .build();

            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
    }

    @Operation(summary = "Listar todos los clientes", description = "Obtiene una lista paginada de todos los clientes activos con sus datos completos", tags = {
            "Gestión de Clientes" })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de clientes obtenida exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('CLIENTE')")
    public ResponseEntity<ApiResponseDTO<Page<ClienteResponseDTO>>> obtenerClientes(
            @Parameter(description = "Número de página (base 0)", example = "0") @RequestParam(defaultValue = "0") @Min(value = 0, message = "El número de página no puede ser negativo") int page,

            @Parameter(description = "Tamaño de página", example = "20") @RequestParam(defaultValue = "20") @Min(value = 1, message = "El tamaño de página debe ser mayor a 0") @Max(value = 100, message = "El tamaño de página no puede ser mayor a 100") int size,

            @Parameter(description = "Campo de ordenamiento", example = "fechaCreacion") @RequestParam(defaultValue = "fechaCreacion") String sortBy,

            @Parameter(description = "Dirección de ordenamiento", example = "desc") @RequestParam(defaultValue = "desc") String sortDir) {

        log.debug("Solicitud de listado de clientes - página: {}, tamaño: {}", page, size);

        try {
            Sort.Direction direction = Sort.Direction.fromString(sortDir);
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

            Page<ClienteResponseDTO> clientes = clienteService.obtenerClientes(pageable);

            ApiResponseDTO<Page<ClienteResponseDTO>> response = ApiResponseDTO.<Page<ClienteResponseDTO>>builder()
                    .success(true)
                    .message("Lista de clientes obtenida exitosamente")
                    .data(clientes)
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error al obtener lista de clientes: {}", e.getMessage());

            ApiResponseDTO<Page<ClienteResponseDTO>> response = ApiResponseDTO.<Page<ClienteResponseDTO>>builder()
                    .success(false)
                    .message("Error interno del servidor")
                    .build();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Obtener cliente por ID", description = "Busca y retorna la información completa de un cliente específico", tags = {
            "Gestión de Clientes" })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente encontrado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('CLIENTE')")
    public ResponseEntity<ApiResponseDTO<ClienteResponseDTO>> obtenerClientePorId(
            @Parameter(description = "ID del cliente", example = "1") @PathVariable Long id) {

        log.debug("Solicitud de cliente por ID: {}", id);

        try {
            ClienteResponseDTO cliente = clienteService.obtenerClientePorId(id);

            ApiResponseDTO<ClienteResponseDTO> response = ApiResponseDTO.<ClienteResponseDTO>builder()
                    .success(true)
                    .message("Cliente encontrado exitosamente")
                    .data(cliente)
                    .build();

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.warn("Cliente no encontrado con ID: {}", id);

            ApiResponseDTO<ClienteResponseDTO> response = ApiResponseDTO.<ClienteResponseDTO>builder()
                    .success(false)
                    .message("Cliente no encontrado con ID: " + id)
                    .build();

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @Operation(summary = "Obtener métricas de clientes", description = "Calcula y retorna análisis estadístico de los clientes: promedio de edad, desviación estándar, etc.", tags = {
            "Análisis y Métricas" })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Métricas calculadas exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/metricas")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponseDTO<ClienteMetricasDTO>> obtenerMetricas(
            @Parameter(description = "Forzar recálculo de métricas", example = "false") @RequestParam(defaultValue = "false") boolean recalcular) {

        log.info("Solicitud de métricas de clientes - recalcular: {}", recalcular);

        try {
            ClienteMetricasDTO metricas = clienteService.obtenerMetricasClientes(recalcular);

            ApiResponseDTO<ClienteMetricasDTO> response = ApiResponseDTO.<ClienteMetricasDTO>builder()
                    .success(true)
                    .message("Métricas calculadas exitosamente")
                    .data(metricas)
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error al calcular métricas de clientes: {}", e.getMessage());

            ApiResponseDTO<ClienteMetricasDTO> response = ApiResponseDTO.<ClienteMetricasDTO>builder()
                    .success(false)
                    .message("Error interno del servidor al calcular métricas")
                    .build();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Buscar clientes por nombre", description = "Busca clientes por nombre y apellido (búsqueda parcial, case-insensitive)", tags = {
            "Búsqueda" })
    @GetMapping("/buscar")
    @PreAuthorize("hasRole('ADMINISTRADOR') or hasRole('CLIENTE')")
    public ResponseEntity<ApiResponseDTO<Page<ClienteResponseDTO>>> buscarClientes(
            @Parameter(description = "Nombre a buscar", example = "Juan") @RequestParam(required = false, defaultValue = "") String nombre,

            @Parameter(description = "Apellido a buscar", example = "Pérez") @RequestParam(required = false, defaultValue = "") String apellido,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("Búsqueda de clientes - nombre: '{}', apellido: '{}'", nombre, apellido);

        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "nombre", "apellido"));
            Page<ClienteResponseDTO> clientes = clienteService.buscarClientesPorNombre(nombre, apellido, pageable);

            ApiResponseDTO<Page<ClienteResponseDTO>> response = ApiResponseDTO.<Page<ClienteResponseDTO>>builder()
                    .success(true)
                    .message("Búsqueda completada exitosamente")
                    .data(clientes)
                    .build();

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error en búsqueda de clientes: {}", e.getMessage());

            ApiResponseDTO<Page<ClienteResponseDTO>> response = ApiResponseDTO.<Page<ClienteResponseDTO>>builder()
                    .success(false)
                    .message("Error interno en la búsqueda")
                    .build();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @Operation(summary = "Buscar clientes por rango de edad", description = "Busca clientes dentro de un rango específico de edades", tags = {
            "Búsqueda" })
    @GetMapping("/edad")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<ApiResponseDTO<Page<ClienteResponseDTO>>> buscarClientesPorEdad(
            @Parameter(description = "Edad mínima", example = "18") @RequestParam @Min(0) @Max(150) Integer edadMinima,

            @Parameter(description = "Edad máxima", example = "65") @RequestParam @Min(0) @Max(150) Integer edadMaxima,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("Búsqueda por edad - rango: {} a {}", edadMinima, edadMaxima);

        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "edad"));
            Page<ClienteResponseDTO> clientes = clienteService.buscarClientesPorEdad(edadMinima, edadMaxima, pageable);

            ApiResponseDTO<Page<ClienteResponseDTO>> response = ApiResponseDTO.<Page<ClienteResponseDTO>>builder()
                    .success(true)
                    .message("Búsqueda por edad completada exitosamente")
                    .data(clientes)
                    .build();

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.warn("Rango de edad inválido: {}", e.getMessage());

            ApiResponseDTO<Page<ClienteResponseDTO>> response = ApiResponseDTO.<Page<ClienteResponseDTO>>builder()
                    .success(false)
                    .message("Rango de edad inválido: " + e.getMessage())
                    .build();

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}