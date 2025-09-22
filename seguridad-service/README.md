# Seguridad Service - Microservicio de Autenticación y Autorización

## Descripción
Microservicio desarrollado con **Java Spring Boot 3** para la gestión de autenticación y autorización de usuarios mediante **JWT (JSON Web Tokens)**. El sistema implementa un sistema de roles con **Administrador** y **Cliente**, utilizando **MySQL** como base de datos.

## Tecnologías Utilizadas
- **Java 17**
- **Spring Boot 3.3.4**
- **Spring Security 6**
- **Spring Data JPA**
- **MySQL 8**
- **JWT (io.jsonwebtoken 0.12.3)**
- **Lombok 1.18.30**
- **MapStruct 1.5.5**
- **Swagger/OpenAPI 3 (SpringDoc 2.2.0)**
- **Maven**

## Arquitectura y Patrones de Diseño

### Patrones Implementados
1. **Builder Pattern**: Utilizado en las entidades `User` y `Role` con Lombok
2. **Strategy Pattern**: Implementado en la asignación de roles en `UserService`
3. **Repository Pattern**: Para el acceso a datos con Spring Data JPA
4. **DTO Pattern**: Para transferencia de datos entre capas
5. **Facade Pattern**: En los servicios de autenticación

### Estructura del Proyecto
```
src/
├── main/
│   ├── java/com/microservice/seguridad/
│   │   ├── config/security/          # Configuración de seguridad
│   │   ├── controller/               # Controladores REST
│   │   ├── dto/                      # Data Transfer Objects
│   │   ├── entity/                   # Entidades JPA
│   │   ├── exception/                # Excepciones personalizadas
│   │   ├── mapper/                   # Mappers con MapStruct
│   │   ├── repository/               # Repositorios JPA
│   │   ├── service/                  # Lógica de negocio
│   │   │   └── jwt/                  # Servicios JWT
│   │   └── SeguridadServiceApplication.java
│   └── resources/
│       ├── application.yml           # Configuración de aplicación
│       └── data.sql                  # Datos iniciales
```

## Configuración de Base de Datos

### Configuración MySQL
- **Host**: localhost:3306
- **Base de datos**: seguridad_db (se crea automáticamente)
- **Usuario**: root
- **Contraseña**: 5991710

### Usuarios Predefinidos
| Username | Contraseña | Rol | Email |
|----------|------------|-----|-------|
| admin | admin123 | ADMINISTRADOR | admin@seguridad.com |
| cliente1 | cliente123 | CLIENTE | cliente1@seguridad.com |

## Endpoints de la API

### Autenticación (`/api/v1/auth`)

#### POST `/auth/login`
Autenticar usuario y obtener tokens JWT.

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login exitoso",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "user": {
      "id": 1,
      "username": "admin",
      "email": "admin@seguridad.com",
      "firstName": "Administrador",
      "lastName": "Sistema",
      "roles": ["ADMINISTRADOR"]
    }
  },
  "timestamp": "2024-09-21T10:30:00"
}
```

#### POST `/auth/register`
Registrar nuevo usuario.

**Request:**
```json
{
  "username": "nuevoUsuario",
  "email": "nuevo@email.com",
  "password": "password123",
  "firstName": "Nombre",
  "lastName": "Apellido",
  "roles": ["CLIENTE"]
}
```

#### POST `/auth/refresh`
Renovar token de acceso.

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### POST `/auth/validate`
Validar token JWT.

**Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Usuarios (`/api/v1/users`)

#### GET `/users/profile`
Obtener perfil del usuario autenticado.

**Headers:**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Administración (`/api/v1/admin`) - Solo ADMINISTRADOR

#### GET `/admin/dashboard`
Acceso al dashboard de administrador.

#### GET `/admin/users`
Listar todos los usuarios (funcionalidad de ejemplo).

### Cliente (`/api/v1/client`) - Solo CLIENTE

#### GET `/client/dashboard`
Acceso al dashboard de cliente.

#### GET `/client/profile`
Información específica del perfil de cliente.

## Instrucciones de Ejecución

### Prerrequisitos
1. **Java 17** instalado
2. **Maven** instalado
3. **MySQL 8** ejecutándose
4. Base de datos configurada con usuario `root` y contraseña `5991710`

### Pasos para ejecutar

1. **Navegar al proyecto**
   ```bash
   cd seguridad-service
   ```

2. **Instalar dependencias**
   ```bash
   mvn clean install
   ```

3. **Ejecutar la aplicación**
   ```bash
   mvn spring-boot:run
   ```

4. **Verificar funcionamiento**
   - La aplicación estará disponible en: `http://localhost:8080`
   - Documentación Swagger UI: `http://localhost:8080/swagger-ui.html`
   - API Docs JSON: `http://localhost:8080/v3/api-docs`

### Compilación
```bash
mvn clean compile
```

### Ejecutar tests
```bash
mvn test
```

## Configuración JWT

- **Secret Key**: Configurada en `application.yml`
- **Tiempo de expiración Access Token**: 24 horas
- **Tiempo de expiración Refresh Token**: 7 días

## Documentación de la API (Swagger)

### Acceso a Swagger UI
Una vez que la aplicación esté ejecutándose, puedes acceder a la documentación interactiva de la API en:

**URL**: `http://localhost:8080/swagger-ui.html`

### Características de Swagger
- **Documentación Interactiva**: Prueba los endpoints directamente desde el navegador
- **Autenticación JWT**: Configurado para usar Bearer tokens
- **Ejemplos de Request/Response**: Cada endpoint incluye ejemplos
- **Validación en Tiempo Real**: Validación de esquemas y tipos de datos
- **Agrupación por Tags**: Endpoints organizados por funcionalidad

### Cómo usar Swagger con JWT

1. **Obtener Token**: Usar el endpoint `/auth/login` para obtener un token JWT
2. **Autorizar en Swagger**: 
   - Hacer clic en el botón "Authorize" en la esquina superior derecha
   - Ingresar: `Bearer {tu_token_jwt}` (sin las llaves)
   - Hacer clic en "Authorize"
3. **Probar Endpoints Protegidos**: Ahora puedes probar todos los endpoints que requieren autenticación

### API Docs en JSON
Para integraciones programáticas, la documentación en formato JSON está disponible en:
**URL**: `http://localhost:8080/v3/api-docs`

## Seguridad

### Características implementadas:
- Autenticación basada en JWT
- Autorización por roles (RBAC)
- Encriptación de contraseñas con BCrypt
- Validación de entrada con Bean Validation
- Manejo global de excepciones
- Protección CORS habilitada

### Roles y Permisos:
- **ADMINISTRADOR**: Acceso completo a todas las funcionalidades
- **CLIENTE**: Acceso limitado a funcionalidades de cliente

## Validaciones

El sistema incluye validaciones para:
- Formato de email válido
- Longitud mínima de contraseñas (6 caracteres)
- Longitud de username (3-50 caracteres)
- Campos obligatorios en requests

## Manejo de Errores

Respuestas estandarizadas para:
- 400 Bad Request: Errores de validación
- 401 Unauthorized: Credenciales inválidas
- 403 Forbidden: Acceso denegado
- 404 Not Found: Recurso no encontrado
- 409 Conflict: Usuario ya existe
- 500 Internal Server Error: Errores del servidor

## Logs

El sistema registra:
- Intentos de autenticación
- Accesos a endpoints protegidos
- Errores y excepciones
- Operaciones de creación de usuarios

## Contacto

Para más información sobre este microservicio, consulte la documentación de la API o contacte al equipo de desarrollo.