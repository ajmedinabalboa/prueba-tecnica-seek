# Colección Postman - Microservices API

Esta colección contiene todas las llamadas a las APIs del proyecto de microservicios, incluyendo casos de éxito y error para cada endpoint.

## 📋 Contenido de la Colección

### 🔐 Seguridad Service (Puerto 8081)
- **Login Exitoso** - Autenticación correcta (200)
- **Login Credenciales Inválidas** - Error de autenticación (401)
- **Login Datos Inválidos** - Errores de validación (422)
- **Validar Token Exitoso** - Validación de JWT (200)
- **Error Interno Servidor** - Simulación de error (500)

### 👥 Cliente Service (Puerto 8082)
- **Registrar Cliente Exitoso** - Registro correcto (200)
- **Registrar Cliente Sin Autorización** - Sin token JWT (401)
- **Registrar Cliente Datos Inválidos** - Errores de validación (422)
- **Listar Clientes Exitoso** - Obtener lista completa (200)
- **Listar Clientes Sin Autorización** - Sin token JWT (401)
- **Obtener Métricas Exitoso** - Estadísticas calculadas (200)
- **Obtener Métricas Sin Clientes** - Error de negocio (422)
- **Error Interno Servidor Cliente** - Simulación de error (500)

### 🌐 API Gateway Routes (Puerto 8080)
- **Login via Gateway** - Autenticación a través del gateway (200)
- **Registrar Cliente via Gateway** - Registro a través del gateway (200)
- **Swagger UI** - Documentación unificada (200)
- **Health Check** - Estado del gateway (200)

## 🚀 Instrucciones de Uso

### 1. Importar la Colección
1. Abrir Postman
2. Click en "Import"
3. Seleccionar el archivo `Microservices_API_Collection.postman_collection.json`
4. Click en "Import"

### 2. Importar el Environment
1. Click en el ícono de engranaje ⚙️ (Manage Environments)
2. Click en "Import"
3. Seleccionar el archivo `Microservices_Environment.postman_environment.json`
4. Click en "Import"
5. Seleccionar "Microservices Environment" como environment activo

### 3. Configurar Variables de Environment
Las siguientes variables están pre-configuradas:
- `base_url`: http://localhost:8081 (Seguridad Service)
- `cliente_url`: http://localhost:8082 (Cliente Service)
- `gateway_url`: http://localhost:8080 (API Gateway)
- `base_url_down`: http://localhost:9999 (Para simular errores 500)
- `jwt_token`: (Se llena automáticamente después del login)

### 4. Flujo de Pruebas Recomendado

#### A. Pruebas Directas a Servicios
1. **Ejecutar "Auth - Login Exitoso"** - Esto guardará automáticamente el JWT token
2. **Probar endpoints de Cliente Service** - Usar el token obtenido
3. **Probar casos de error** - Verificar manejo de excepciones

#### B. Pruebas a través del API Gateway
1. **Ejecutar "Gateway - Login via Gateway"** - Login a través del gateway
2. **Probar "Gateway - Registrar Cliente via Gateway"** - Registro a través del gateway
3. **Verificar "Gateway - Swagger UI"** - Documentación unificada
4. **Revisar "Gateway - Health Check"** - Estado del sistema

## 📊 Códigos de Respuesta Incluidos

### ✅ Casos de Éxito (200)
- Login exitoso con token JWT
- Registro de cliente correcto
- Listado de clientes
- Métricas estadísticas
- Acceso a documentación Swagger

### ❌ Errores de Autenticación (401)
- Credenciales incorrectas
- Token JWT faltante o inválido
- Acceso no autorizado a endpoints protegidos

### ⚠️ Errores de Validación (422)
- Datos de entrada inválidos
- Campos requeridos vacíos
- Reglas de negocio violadas
- No hay clientes para calcular métricas

### 💥 Errores de Servidor (500)
- Simulación de servicios caídos
- Errores internos del servidor
- Problemas de conectividad

## 🔧 Características Especiales

### Automatización de Token JWT
- El login exitoso guarda automáticamente el token
- El token se usa automáticamente en requests subsecuentes
- No necesitas copiar/pegar tokens manualmente

### Variables de Environment
- URLs configurables por environment
- Fácil cambio entre desarrollo/testing/producción
- Simulación de servicios caídos para testing

### Casos de Error Realistas
- Ejemplos de respuestas reales del servidor
- Estructura consistente de mensajes de error
- Códigos HTTP apropiados según el tipo de error

## 📝 Ejemplos de Datos

### Cliente Válido
```json
{
    "nombre": "Juan",
    "apellido": "Pérez",
    "edad": 30,
    "fechaNacimiento": "1995-03-15"
}
```

### Cliente Inválido (para testing de validaciones)
```json
{
    "nombre": "",
    "apellido": "",
    "edad": -5,
    "fechaNacimiento": "2030-12-31"
}
```

### Login Exitoso
```json
{
    "username": "admin",
    "password": "admin123"
}
```

## 🎯 Testing Scenarios

### Scenario 1: Flujo Completo Exitoso
1. Login → Registrar Cliente → Listar Clientes → Obtener Métricas

### Scenario 2: Manejo de Errores de Autenticación
1. Login con credenciales incorrectas
2. Intentar acceder sin token
3. Usar token expirado

### Scenario 3: Validación de Datos
1. Enviar datos inválidos
2. Campos requeridos vacíos
3. Valores fuera de rango

### Scenario 4: Errores de Servidor
1. Servicio no disponible
2. Timeout de conexión
3. Error interno del servidor

## 🔄 Configuración para Diferentes Environments

### Development
```
base_url: http://localhost:8081
gateway_url: http://localhost:8080
```

### Testing
```
base_url: http://test-server:8081
gateway_url: http://test-server:8080
```

### Production
```
base_url: https://api.production.com
gateway_url: https://gateway.production.com
```

## 📚 Documentación Adicional

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Gateway Health**: http://localhost:8080/actuator/health
- **Seguridad Service Health**: http://localhost:8081/actuator/health
- **Cliente Service Health**: http://localhost:8082/actuator/health

## 🐛 Troubleshooting

### Problema: JWT Token no se guarda automáticamente
**Solución**: Verificar que el environment "Microservices Environment" esté seleccionado

### Problema: Error 401 en requests autenticados
**Solución**: Ejecutar primero "Auth - Login Exitoso" para obtener un token válido

### Problema: Error de conexión
**Solución**: Verificar que los servicios estén ejecutándose en los puertos correctos

### Problema: Error 500 en todos los requests
**Solución**: Cambiar la variable `base_url_down` por `base_url` en el environment

## 📞 Soporte

Para reportar problemas o sugerir mejoras:
- Revisar la documentación Swagger
- Verificar logs de los servicios
- Comprobar configuración de variables de environment