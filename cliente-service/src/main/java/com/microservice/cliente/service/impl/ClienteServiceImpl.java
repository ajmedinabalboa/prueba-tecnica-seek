package com.microservice.cliente.service.impl;

import com.microservice.cliente.model.dto.ClienteMetricasDTO;
import com.microservice.cliente.model.dto.ClienteRegistroDTO;
import com.microservice.cliente.model.dto.ClienteResponseDTO;
import com.microservice.cliente.model.entity.Cliente;
import com.microservice.cliente.model.entity.ClienteMetricas;
import com.microservice.cliente.repository.ClienteMetricasRepository;
import com.microservice.cliente.repository.ClienteRepository;
import com.microservice.cliente.service.ClienteService;
import com.microservice.cliente.service.mapper.ClienteMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Implementación del servicio de gestión de clientes.
 * Incluye lógica de negocio, validaciones y cálculos estadísticos.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMetricasRepository clienteMetricasRepository;
    private final ClienteMapper clienteMapper;

    @Value("${app.cliente.analytics.esperanza-vida-promedio:75}")
    private int esperanzaVidaPromedio;

    @Value("${app.cliente.analytics.factor-vida-saludable:1.1}")
    private double factorVidaSaludable;

    @Override
    public ClienteResponseDTO registrarCliente(ClienteRegistroDTO clienteRegistroDTO) {
        log.info("Iniciando registro de cliente: {} {}",
                clienteRegistroDTO.getNombre(), clienteRegistroDTO.getApellido());

        // Validar que no exista un cliente duplicado
        boolean existe = clienteRepository.existsByNombreAndApellidoAndFechaNacimientoAndActivoTrue(
                clienteRegistroDTO.getNombre(),
                clienteRegistroDTO.getApellido(),
                clienteRegistroDTO.getFechaNacimiento());

        if (existe) {
            log.warn("Intento de registro de cliente duplicado: {} {} - {}",
                    clienteRegistroDTO.getNombre(),
                    clienteRegistroDTO.getApellido(),
                    clienteRegistroDTO.getFechaNacimiento());
            throw new RuntimeException("Ya existe un cliente con el mismo nombre, apellido y fecha de nacimiento");
        }

        // Validar coherencia entre edad y fecha de nacimiento
        validarCoherenciaEdadFechaNacimiento(clienteRegistroDTO.getEdad(), clienteRegistroDTO.getFechaNacimiento());

        // Mapear DTO a entidad
        Cliente cliente = clienteMapper.toEntity(clienteRegistroDTO);

        // Guardar cliente
        Cliente clienteGuardado = clienteRepository.save(cliente);

        // Invalidar cache de métricas
        invalidarCacheMetricas();

        log.info("Cliente registrado exitosamente con ID: {}", clienteGuardado.getId());

        // Mapear a DTO de respuesta con campos calculados
        return mapearClienteConCamposCalculados(clienteGuardado);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> obtenerClientes(Pageable pageable) {
        log.debug("Obteniendo clientes activos con paginación: página {}, tamaño {}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<Cliente> clientes = clienteRepository.findByActivoOrderByFechaCreacionDesc(true, pageable);

        return clientes.map(this::mapearClienteConCamposCalculados);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerClientePorId(Long id) {
        log.debug("Buscando cliente por ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .filter(c -> c.getActivo())
                .orElseThrow(() -> {
                    log.warn("Cliente no encontrado o inactivo con ID: {}", id);
                    return new RuntimeException("Cliente no encontrado con ID: " + id);
                });

        return mapearClienteConCamposCalculados(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> buscarClientesPorNombre(String nombre, String apellido, Pageable pageable) {
        log.debug("Buscando clientes por nombre: '{}' y apellido: '{}'", nombre, apellido);

        String nombreBusqueda = nombre != null ? nombre.trim() : "";
        String apellidoBusqueda = apellido != null ? apellido.trim() : "";

        Page<Cliente> clientes = clienteRepository.findByNombreAndApellidoContainingIgnoreCase(
                nombreBusqueda, apellidoBusqueda, pageable);

        return clientes.map(this::mapearClienteConCamposCalculados);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> buscarClientesPorEdad(Integer edadMinima, Integer edadMaxima, Pageable pageable) {
        log.debug("Buscando clientes por rango de edad: {} - {}", edadMinima, edadMaxima);

        // Validar rango de edad
        if (edadMinima < 0 || edadMaxima < 0 || edadMinima > edadMaxima) {
            throw new IllegalArgumentException("Rango de edad inválido");
        }

        Page<Cliente> clientes = clienteRepository.findByEdadBetweenAndActivoTrueOrderByEdadAsc(
                edadMinima, edadMaxima, pageable);

        return clientes.map(this::mapearClienteConCamposCalculados);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteMetricasDTO obtenerMetricasClientes(boolean recalcular) {
        log.debug("Obteniendo métricas de clientes. Recalcular: {}", recalcular);

        ClienteMetricas metricas = null;

        if (!recalcular) {
            // Intentar obtener métricas del cache
            metricas = clienteMetricasRepository.findByFechaCalculo(LocalDate.now())
                    .orElse(null);
        }

        if (metricas == null || !metricas.estanActualizadas()) {
            log.info("Recalculando métricas de clientes");
            metricas = calcularYGuardarMetricas();
        }

        return mapearMetricasConCamposCalculados(metricas);
    }

    @Override
    public ClienteResponseDTO actualizarCliente(Long id, ClienteRegistroDTO clienteRegistroDTO) {
        log.info("Actualizando cliente con ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .filter(c -> c.getActivo())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));

        // Validar coherencia entre edad y fecha de nacimiento
        validarCoherenciaEdadFechaNacimiento(clienteRegistroDTO.getEdad(), clienteRegistroDTO.getFechaNacimiento());

        // Actualizar campos
        clienteMapper.updateEntityFromDto(clienteRegistroDTO, cliente);

        Cliente clienteActualizado = clienteRepository.save(cliente);

        // Invalidar cache de métricas
        invalidarCacheMetricas();

        log.info("Cliente actualizado exitosamente: {}", id);

        return mapearClienteConCamposCalculados(clienteActualizado);
    }

    @Override
    public void desactivarCliente(Long id) {
        log.info("Desactivando cliente con ID: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));

        cliente.setActivo(false);
        clienteRepository.save(cliente);

        // Invalidar cache de métricas
        invalidarCacheMetricas();

        log.info("Cliente desactivado exitosamente: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> obtenerClientesMasJovenes(int limite) {
        log.debug("Obteniendo {} clientes más jóvenes", limite);

        Pageable pageable = PageRequest.of(0, limite);
        List<Cliente> clientes = clienteRepository.findClientesMasJovenes(pageable);

        return clienteRepository.findByActivoOrderByFechaCreacionDesc(true, pageable)
                .map(this::mapearClienteConCamposCalculados);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteResponseDTO> obtenerClientesMayorEdad(int limite) {
        log.debug("Obteniendo {} clientes de mayor edad", limite);

        Pageable pageable = PageRequest.of(0, limite);
        List<Cliente> clientes = clienteRepository.findClientesMayorEdad(pageable);

        return clienteRepository.findByActivoOrderByFechaCreacionDesc(true, pageable)
                .map(this::mapearClienteConCamposCalculados);
    }

    /**
     * Mapea un cliente con campos calculados adicionales.
     */
    private ClienteResponseDTO mapearClienteConCamposCalculados(Cliente cliente) {
        ClienteResponseDTO dto = clienteMapper.toResponseDto(cliente);

        // Calcular fechas estimadas
        dto.setFechaEstimadaEsperanzaVida(
                cliente.calcularFechaEsperanzaVida(esperanzaVidaPromedio));
        dto.setFechaEstimadaVidaSaludable(
                cliente.calcularFechaEsperanzaVidaSaludable(esperanzaVidaPromedio, factorVidaSaludable));

        // Calcular campos adicionales
        dto.setEsMayorDeEdad(cliente.esMayorDeEdad());
        dto.setAñosDesdeRegistro(cliente.getAñosDesdeCreacion());

        return dto;
    }

    /**
     * Calcula y guarda métricas actualizadas.
     */
    private ClienteMetricas calcularYGuardarMetricas() {
        Long totalClientes = clienteRepository.countByActivoTrue();

        if (totalClientes == 0) {
            return ClienteMetricas.builder()
                    .fechaCalculo(LocalDate.now())
                    .totalClientes(0)
                    .build();
        }

        // Calcular métricas estadísticas
        BigDecimal promedioEdad = clienteRepository.findPromedioEdadClientesActivos()
                .orElse(BigDecimal.ZERO);
        BigDecimal desviacionEstandar = clienteRepository.findDesviacionEstandarEdadClientesActivos()
                .orElse(BigDecimal.ZERO);
        Integer edadMinima = clienteRepository.findEdadMinimaClientesActivos()
                .orElse(0);
        Integer edadMaxima = clienteRepository.findEdadMaximaClientesActivos()
                .orElse(0);        

        List<Integer> modas = clienteRepository.findModaEdadClientesActivos();
        Integer moda = modas.isEmpty() ? null : modas.get(0);

        // Crear y guardar métricas
        ClienteMetricas metricas = ClienteMetricas.builder()
                .fechaCalculo(LocalDate.now())
                .totalClientes(totalClientes.intValue())
                .promedioEdad(promedioEdad.setScale(2, RoundingMode.HALF_UP))
                .desviacionEstandarEdad(desviacionEstandar.setScale(2, RoundingMode.HALF_UP))
                .edadMinima(edadMinima)
                .edadMaxima(edadMaxima)                
                .modaEdad(moda)
                .build();

        // Eliminar métricas del día actual si existen
        clienteMetricasRepository.findByFechaCalculo(LocalDate.now())
                .ifPresent(clienteMetricasRepository::delete);

        return clienteMetricasRepository.save(metricas);
    }

    /**
     * Mapea métricas con campos calculados adicionales.
     */
    private ClienteMetricasDTO mapearMetricasConCamposCalculados(ClienteMetricas metricas) {
        Long clientesMayores = clienteRepository.countClientesMayoresEdad();
        Long clientesMenores = clienteRepository.countClientesMenoresEdad();

        BigDecimal porcentajeMayores = BigDecimal.ZERO;
        if (metricas.getTotalClientes() > 0) {
            porcentajeMayores = BigDecimal.valueOf(clientesMayores)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(metricas.getTotalClientes()), 2, RoundingMode.HALF_UP);
        }

        long minutosDesdeActualizacion = 0;
        if (metricas.getUltimaActualizacion() != null) {
            minutosDesdeActualizacion = ChronoUnit.MINUTES.between(
                    metricas.getUltimaActualizacion(), LocalDateTime.now());
        }

        return ClienteMetricasDTO.builder()
                .totalClientes(metricas.getTotalClientes())
                .promedioEdad(metricas.getPromedioEdad())
                .desviacionEstandarEdad(metricas.getDesviacionEstandarEdad())
                .edadMinima(metricas.getEdadMinima())
                .edadMaxima(metricas.getEdadMaxima())
                .medianaEdad(metricas.getMedianaEdad())
                .modaEdad(metricas.getModaEdad())
                .rangoEdades(metricas.getEdadMaxima() - metricas.getEdadMinima())
                .porcentajeMayoresEdad(porcentajeMayores)
                .clientesMenoresEdad(clientesMenores.intValue())
                .clientesMayoresEdad(clientesMayores.intValue())
                .ultimaActualizacion(metricas.getUltimaActualizacion())
                .minutosDesdeActualizacion(minutosDesdeActualizacion)
                .metricsActualizadas(metricas.estanActualizadas())
                .build();
    }

    /**
     * Valida la coherencia entre edad y fecha de nacimiento.
     */
    private void validarCoherenciaEdadFechaNacimiento(Integer edad, LocalDate fechaNacimiento) {
        int edadCalculada = LocalDate.now().getYear() - fechaNacimiento.getYear();

        // Ajustar si no ha pasado el cumpleaños este año
        if (LocalDate.now().getDayOfYear() < fechaNacimiento.getDayOfYear()) {
            edadCalculada--;
        }

        if (Math.abs(edad - edadCalculada) > 1) { // Permitir diferencia de 1 año por cumpleaños
            throw new IllegalArgumentException(
                    "La edad proporcionada no es coherente con la fecha de nacimiento");
        }
    }

    /**
     * Invalida el cache de métricas eliminando las del día actual.
     */
    private void invalidarCacheMetricas() {
        clienteMetricasRepository.findByFechaCalculo(LocalDate.now())
                .ifPresent(metricas -> {
                    clienteMetricasRepository.delete(metricas);
                    log.debug("Cache de métricas invalidado");
                });
    }
}