# Cliente Service - Microservicio de Gestión de Clientes

## 📋 Descripción

Microservicio desarrollado con **Java Spring Boot 3** para la gestión integral de clientes con capacidades avanzadas de análisis estadístico. El sistema permite registrar, consultar y analizar datos de clientes, incluyendo cálculos de métricas como promedio de edad, desviación estándar, y estimaciones de esperanza de vida.

## 🚀 Características Principales

### Gestión de Clientes
- ✅ **Registro de clientes** con validaciones de negocio
- ✅ **Consulta paginada** de clientes activos
- ✅ **Búsqueda avanzada** por nombre, apellido y rango de edad
- ✅ **Prevención de duplicados** automática
- ✅ **Eliminación lógica** (soft delete)

### Análisis Estadístico
- 📊 **Promedio de edad** de todos los clientes
- 📈 **Desviación estándar** de las edades
- 📉 **Mediana y moda** de edades
- 🎯 **Rango de edades** (mínima y máxima)
- 📊 **Porcentaje de mayores de edad**
- 📅 **Fecha estimada de esperanza de vida**
- 🌟 **Cache de métricas** para optimización

### Seguridad y Autorización
- 🔐 **Autenticación JWT** integrada
- 👥 **Control de acceso por roles**:
  - **ADMINISTRADOR**: Acceso completo
  - **CLIENTE**: Acceso limitado a consultas
- 🛡️ **CORS configurado** para frontend
- 🔒 **Endpoints protegidos** según roles

### Arquitectura y Calidad
- 🏗️ **Patrones de diseño**: Repository, Builder, Strategy, Facade
- 📝 **Documentación OpenAPI/Swagger** completa
- 🐛 **Manejo global de excepciones**
- ✅ **Validaciones robustas** con Bean Validation
- 📊 **Métricas Prometheus** integradas
- 🗃️ **Migraciones Flyway** para base de datos

## 🛠️ Stack Tecnológico

- **Java 17** - Lenguaje de programación
- **Spring Boot 3.3.4** - Framework principal
- **Spring Security 6** - Seguridad y autenticación
- **Spring Data JPA** - Persistencia de datos
- **MySQL 8** - Base de datos
- **Flyway** - Migraciones de base de datos
- **JWT (jsonwebtoken)** - Tokens de autenticación
- **Lombok** - Reducción de código boilerplate
- **MapStruct** - Mapeo automático de objetos
- **SpringDoc OpenAPI** - Documentación de API
- **Maven** - Gestión de dependencias

## 📦 Instalación y Configuración

### Prerrequisitos
- Java 17 o superior
- Maven 3.6+
- MySQL 8.0+
- Git

### 1. Clonar el Repositorio
```bash
git clone <repository-url>
cd cliente-service
```

### 2. Configurar Base de Datos
Crear base de datos en MySQL:
```sql
CREATE DATABASE cliente_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Configurar Variables de Entorno
Editar `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/cliente_db?createDatabaseIfNotExist=true
    username: root
    password: tu_password
```

### 4. Ejecutar Migraciones
Las migraciones de Flyway se ejecutan automáticamente al iniciar la aplicación.

### 5. Ejecutar la Aplicación
```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8082`

## 📚 Documentación de la API

### Swagger UI
- **Local**: http://localhost:8082/api/v1/swagger-ui.html
- **A través del Gateway**: http://localhost:8080/swagger-ui.html

### Endpoints Principales

#### Gestión de Clientes
```http
POST /api/v1/clientes
GET /api/v1/clientes
GET /api/v1/clientes/{id}
GET /api/v1/clientes/buscar?nombre={nombre}&apellido={apellido}
GET /api/v1/clientes/edad?edadMinima={min}&edadMaxima={max}
```

#### Métricas y Análisis
```http
GET /api/v1/clientes/metricas?recalcular={true/false}
```

### Ejemplo de Registro de Cliente
```json
{
  "nombre": "Juan",
  "apellido": "Pérez",
  "edad": 25,
  "fechaNacimiento": "1999-03-15"
}
```

### Ejemplo de Respuesta con Métricas
```json
{
  "success": true,
  "message": "Métricas calculadas exitosamente",
  "data": {
    "totalClientes": 150,
    "promedioEdad": 32.50,
    "desviacionEstandarEdad": 8.75,
    "edadMinima": 18,
    "edadMaxima": 85,
    "medianaEdad": 31.00,
    "modaEdad": 25,
    "porcentajeMayoresEdad": 95.33
  }
}
```

## 🔐 Autenticación

### Obtener Token JWT
1. Autenticarse en el **seguridad-service** (puerto 8081):
```http
POST http://localhost:8081/api/v1/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

2. Usar el token en las peticiones:
```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Usuarios de Prueba
- **Administrador**: `admin` / `admin123`
- **Cliente**: `cliente1` / `cliente123`

## 🏗️ Arquitectura del Proyecto

```
src/main/java/com/microservice/cliente/
├── config/
│   ├── security/          # Configuración de seguridad
│   └── OpenApiConfig.java # Configuración de Swagger
├── controller/            # Controladores REST
├── exception/             # Manejo global de excepciones
├── model/
│   ├── dto/              # Data Transfer Objects
│   └── entity/           # Entidades JPA
├── repository/           # Repositorios de datos
└── service/
    ├── impl/             # Implementaciones de servicios
    └── mapper/           # Mappers con MapStruct
```

## 🧪 Pruebas

### Ejecutar Pruebas Unitarias
```bash
mvn test
```

### Ejecutar Pruebas de Integración
```bash
mvn integration-test
```

### Coverage Report
```bash
mvn jacoco:report
```

## 📊 Monitoreo y Métricas

### Actuator Endpoints
- **Health**: http://localhost:8082/api/v1/actuator/health
- **Metrics**: http://localhost:8082/api/v1/actuator/metrics
- **Prometheus**: http://localhost:8082/api/v1/actuator/prometheus

### Logging
Los logs se guardan en:
- **Consola**: Formato colorizado para desarrollo
- **Archivo**: `logs/cliente-service.log`

## 🐳 Despliegue

### Docker
```dockerfile
FROM openjdk:17-jre-slim
COPY target/cliente-service-*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Kubernetes
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: cliente-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: cliente-service
  template:
    metadata:
      labels:
        app: cliente-service
    spec:
      containers:
      - name: cliente-service
        image: cliente-service:latest
        ports:
        - containerPort: 8082
```

## ⚙️ Variables de Configuración

| Variable | Descripción | Valor por Defecto |
|----------|-------------|-------------------|
| `app.cliente.analytics.esperanza-vida-promedio` | Esperanza de vida promedio | 75 |
| `app.cliente.analytics.factor-vida-saludable` | Factor de vida saludable | 1.1 |
| `app.cliente.pagination.default-page-size` | Tamaño de página por defecto | 20 |
| `app.cliente.pagination.max-page-size` | Tamaño máximo de página | 100 |

## 🤝 Integración con Otros Servicios

### API Gateway
El servicio se integra con el API Gateway en el puerto 8080:
- **Rutas**: `/clientes/**`
- **Documentación**: `/cliente-docs/**`

### Seguridad Service
Integración para autenticación JWT:
- **URL**: http://localhost:8081
- **Validación de tokens**: Automática

## 📈 Roadmap

- [ ] **Cache Redis** para métricas frecuentes
- [ ] **Cola de mensajes** con RabbitMQ para eventos
- [ ] **Exportación de datos** en CSV/Excel
- [ ] **Dashboard en tiempo real** con WebSockets
- [ ] **Machine Learning** para predicciones
- [ ] **GraphQL** como alternativa a REST
- [ ] **Kubernetes Helm Charts**
- [ ] **CI/CD Pipeline** con GitHub Actions

## 👨‍💻 Autor

**Alvaro Javier Medina Balboa**
- Email: alvaro.medina.developer@gmail.com
- GitHub: https://github.com/ajmedinabalboa
- LinkedIn: [Perfil de LinkedIn]

## 📄 Licencia

Este proyecto está bajo la Licencia MIT. Ver el archivo `LICENSE` para más detalles.

## 🆘 Soporte

Para reportar bugs o solicitar nuevas características:
1. Crear un **Issue** en GitHub
2. Proporcionar información detallada del problema
3. Incluir logs relevantes si es posible

---

*Desarrollado con ❤️ usando Spring Boot 3 y las mejores prácticas de desarrollo*