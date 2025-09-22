# API Gateway - Microservicios

API Gateway desarrollado con Spring Boot 3 y Spring Cloud Gateway que actúa como punto de entrada único para todos los microservicios del sistema.

## 🚀 Características

- **Framework**: Spring Boot 3.3.4 + Spring Cloud Gateway
- **Puerto**: 8080
- **Documentación**: Swagger UI unificada
- **CORS**: Habilitado para `http://localhost:3000`
- **Logging**: Registro detallado de todas las peticiones

## 📋 Funcionalidades

### Enrutamiento
- **`/seguridad/**`** → Redirige al microservicio `seguridad-service` en `http://localhost:8081`

### Documentación API
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **API Docs**: `http://localhost:8080/v3/api-docs`
- **Seguridad Service Docs**: `http://localhost:8080/seguridad/v3/api-docs`

### Endpoints del Gateway
- **Health Check**: `GET http://localhost:8080/health`
- **Gateway Routes**: `GET http://localhost:8080/actuator/gateway/routes`

## 🛠️ Configuración

### Microservicios
Las URLs de los microservicios se configuran en `application.yml`:

```yaml
microservices:
  seguridad-service:
    url: http://localhost:8081
    api-docs: ${microservices.seguridad-service.url}/api/v1/v3/api-docs
```

### CORS
Configurado para permitir peticiones desde:
- `http://localhost:3000` (Frontend)

### Logging
- Registra método HTTP, URL, timestamp y headers importantes
- Logs de respuesta con códigos de estado
- Logs de errores detallados

## 🚀 Ejecución

### Prerrequisitos
- Java 17+
- Maven 3.6+
- Microservicio `seguridad-service` ejecutándose en puerto 8081

### Comandos

```bash
# Compilar el proyecto
mvn clean compile

# Ejecutar el API Gateway
mvn spring-boot:run

# Ejecutar en background
mvn spring-boot:run &
```

### Verificación
Una vez iniciado, el API Gateway estará disponible en:
- **URL Base**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`

## 📚 Ejemplos de Uso

### Autenticación a través del Gateway
```bash
# Login a través del API Gateway
curl -X POST http://localhost:8080/seguridad/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### Consultar perfil de usuario
```bash
# Obtener perfil (requiere token JWT)
curl -X GET http://localhost:8080/seguridad/users/profile \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 🔧 Estructura del Proyecto

```
api-gateway/
├── src/main/java/com/microservice/gateway/
│   ├── ApiGatewayApplication.java          # Clase principal
│   ├── config/
│   │   └── OpenApiConfig.java              # Configuración Swagger
│   ├── controller/
│   │   └── OpenApiController.java          # Controlador documentación
│   └── filter/
│       └── RequestLoggingFilter.java       # Filtro de logging
├── src/main/resources/
│   └── application.yml                     # Configuración principal
├── pom.xml                                 # Dependencias Maven
└── README.md                               # Documentación
```

## 🧪 Testing

### Health Check
```bash
curl http://localhost:8080/health
```

### Verificar Rutas
```bash
curl http://localhost:8080/actuator/gateway/routes
```

### Swagger UI
Abrir en navegador: `http://localhost:8080/swagger-ui.html`

## 🔒 Seguridad

El API Gateway:
- **No maneja autenticación**: Delega la autenticación al microservicio correspondiente
- **Reenvía headers**: Incluye `Authorization` y otros headers importantes
- **CORS configurado**: Permite peticiones cross-origin desde el frontend

## 📊 Monitoring

- **Actuator endpoints** habilitados para monitoreo
- **Logs estructurados** con timestamps y códigos de estado
- **Health checks** para verificar conectividad con microservicios

## 🛡️ Troubleshooting

### Problemas Comunes

1. **Error 503 en Swagger**: Verificar que `seguridad-service` esté ejecutándose en puerto 8081
2. **CORS errors**: Verificar configuración de origins permitidos
3. **Rutas no funcionan**: Verificar configuración de predicates en `application.yml`

### Logs Útiles
```bash
# Ver logs del gateway
tail -f logs/api-gateway.log

# Ver logs en tiempo real
mvn spring-boot:run | grep "RequestLoggingFilter"
```