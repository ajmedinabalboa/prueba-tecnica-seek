package com.microservice.cliente.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI/Swagger para el microservicio de clientes.
 * Define la documentación de la API y esquemas de seguridad.
 * 
 * @author Alvaro Javier Medina Balboa
 * @version 1.0.0
 */
@Configuration
@OpenAPIDefinition(info = @Info(title = "Cliente Service API", version = "1.0.0", description = """
        Microservicio de gestión de clientes con análisis de datos estadísticos.

        ## Características Principales

        ### Gestión de Clientes
        - **Registro de clientes**: Crear nuevos clientes con validaciones de negocio
        - **Consulta de clientes**: Listar y buscar clientes con paginación
        - **Análisis de datos**: Cálculos estadísticos avanzados sobre los datos de clientes

        ### Métricas y Análisis
        - **Promedio de edad**: Cálculo del promedio de edad de todos los clientes
        - **Desviación estándar**: Análisis de dispersión de edades
        - **Mediana y moda**: Indicadores estadísticos adicionales
        - **Esperanza de vida**: Cálculo de fechas estimadas de eventos futuros

        ### Seguridad
        - **Autenticación JWT**: Integración con sistema de autenticación
        - **Autorización por roles**: Control de acceso basado en roles (ADMINISTRADOR, CLIENTE)
        - **CORS configurado**: Soporte para aplicaciones frontend

        ### Características Técnicas
        - **Spring Boot 3**: Framework moderno con Java 17
        - **Base de datos MySQL**: Persistencia con JPA/Hibernate
        - **Migraciones Flyway**: Control de versiones de base de datos
        - **Validaciones robustas**: Validación de datos de entrada
        - **Manejo de errores**: Respuestas consistentes para todos los errores
        - **Logging estructurado**: Trazabilidad completa de operaciones
        - **Métricas Prometheus**: Monitoreo y observabilidad

        ## Roles y Permisos

        ### ADMINISTRADOR
        - Acceso completo a todas las funcionalidades
        - Gestión de clientes (crear, leer, actualizar, eliminar)
        - Acceso a métricas y análisis estadísticos
        - Búsquedas avanzadas por edad

        ### CLIENTE
        - Registro de nuevos clientes
        - Consulta de listado de clientes
        - Búsqueda básica por nombre

        ## Códigos de Respuesta

        - **200 OK**: Operación exitosa
        - **201 Created**: Cliente registrado exitosamente
        - **400 Bad Request**: Datos de entrada inválidos
        - **401 Unauthorized**: No autenticado
        - **403 Forbidden**: Sin permisos para el recurso
        - **404 Not Found**: Cliente no encontrado
        - **422 Unprocessable Entity**: Error de negocio (cliente duplicado, etc.)
        - **500 Internal Server Error**: Error interno del servidor
        """, contact = @Contact(name = "Alvaro Javier Medina Balboa", email = "alvaro.medina.developer@gmail.com", url = "https://github.com/ajmedinabalboa"), license = @License(name = "MIT License", url = "https://opensource.org/licenses/MIT")), servers = {
        @Server(url = "http://localhost:8082/api/v1", description = "Servidor de Desarrollo Local"),
        @Server(url = "http://localhost:8080/clientes", description = "A través del API Gateway")
})
@SecurityScheme(name = "Bearer Authentication", type = SecuritySchemeType.HTTP, bearerFormat = "JWT", scheme = "bearer", description = "Ingrese el token JWT en el formato: Bearer {token}")
public class OpenApiConfig {
    // Esta clase solo necesita las anotaciones para configurar OpenAPI
}