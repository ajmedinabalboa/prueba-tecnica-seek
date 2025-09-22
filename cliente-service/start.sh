#!/bin/bash

# Cliente Service - Script de inicio para Linux/Mac
# Autor: Alvaro Javier Medina Balboa

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Función para imprimir headers
print_header() {
    echo -e "${BLUE}================================================================${NC}"
    echo -e "${BLUE}           CLIENTE SERVICE - MICROSERVICIO DE CLIENTES${NC}"
    echo -e "${BLUE}================================================================${NC}"
    echo
}

# Función para verificar dependencias
check_dependencies() {
    echo -e "${YELLOW}[INFO]${NC} Verificando dependencias..."
    
    # Verificar Java
    if ! command -v java &> /dev/null; then
        echo -e "${RED}[ERROR]${NC} Java no está instalado o no está en el PATH"
        echo "Por favor, instala Java 17 o superior"
        exit 1
    fi
    
    # Verificar Maven
    if ! command -v mvn &> /dev/null; then
        echo -e "${RED}[ERROR]${NC} Maven no está instalado o no está en el PATH"
        echo "Por favor, instala Maven 3.6+"
        exit 1
    fi
    
    echo -e "${GREEN}[SUCCESS]${NC} Dependencias verificadas"
    echo
}

# Función para mostrar el menú
show_menu() {
    echo -e "${BLUE}================================================================${NC}"
    echo -e "${BLUE}                        MENU DE OPCIONES${NC}"
    echo -e "${BLUE}================================================================${NC}"
    echo "1. Instalar dependencias (mvn clean install)"
    echo "2. Ejecutar en modo desarrollo (perfil dev)"
    echo "3. Ejecutar en modo testing (perfil test)"
    echo "4. Ejecutar tests unitarios"
    echo "5. Ejecutar tests de integración"
    echo "6. Generar reporte de cobertura"
    echo "7. Limpiar proyecto (mvn clean)"
    echo "8. Ver logs en tiempo real"
    echo "9. Verificar estado de la aplicación"
    echo "10. Construir imagen Docker"
    echo "0. Salir"
    echo -e "${BLUE}================================================================${NC}"
    echo
}

# Función para instalar dependencias
install_dependencies() {
    echo -e "${YELLOW}[INFO]${NC} Instalando dependencias..."
    mvn clean install -DskipTests
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}[SUCCESS]${NC} Dependencias instaladas exitosamente"
    else
        echo -e "${RED}[ERROR]${NC} Error al instalar dependencias"
    fi
}

# Función para ejecutar en desarrollo
run_dev() {
    echo -e "${YELLOW}[INFO]${NC} Iniciando aplicación en modo desarrollo..."
    echo -e "${YELLOW}[INFO]${NC} URL: http://localhost:8082"
    echo -e "${YELLOW}[INFO]${NC} Swagger: http://localhost:8082/api/v1/swagger-ui.html"
    echo -e "${YELLOW}[INFO]${NC} Actuator: http://localhost:8082/api/v1/actuator/health"
    echo
    echo "Presiona Ctrl+C para detener la aplicación"
    mvn spring-boot:run -Dspring-boot.run.profiles=dev
}

# Función para ejecutar en testing
run_test() {
    echo -e "${YELLOW}[INFO]${NC} Iniciando aplicación en modo testing..."
    echo -e "${YELLOW}[INFO]${NC} URL: http://localhost:8082"
    echo -e "${YELLOW}[INFO]${NC} Base de datos H2 en memoria será utilizada"
    echo
    echo "Presiona Ctrl+C para detener la aplicación"
    mvn spring-boot:run -Dspring-boot.run.profiles=test
}

# Función para ejecutar tests unitarios
run_unit_tests() {
    echo -e "${YELLOW}[INFO]${NC} Ejecutando tests unitarios..."
    mvn test
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}[SUCCESS]${NC} Todos los tests pasaron exitosamente"
    else
        echo -e "${RED}[ERROR]${NC} Algunos tests fallaron"
    fi
}

# Función para ejecutar tests de integración
run_integration_tests() {
    echo -e "${YELLOW}[INFO]${NC} Ejecutando tests de integración..."
    mvn integration-test
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}[SUCCESS]${NC} Todos los tests de integración pasaron"
    else
        echo -e "${RED}[ERROR]${NC} Algunos tests de integración fallaron"
    fi
}

# Función para generar reporte de cobertura
generate_coverage() {
    echo -e "${YELLOW}[INFO]${NC} Generando reporte de cobertura..."
    mvn clean test jacoco:report
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}[SUCCESS]${NC} Reporte generado en: target/site/jacoco/index.html"
        read -p "¿Deseas abrir el reporte? (s/n): " open_report
        if [[ $open_report =~ ^[Ss]$ ]]; then
            if command -v xdg-open &> /dev/null; then
                xdg-open target/site/jacoco/index.html
            elif command -v open &> /dev/null; then
                open target/site/jacoco/index.html
            fi
        fi
    else
        echo -e "${RED}[ERROR]${NC} Error al generar reporte de cobertura"
    fi
}

# Función para limpiar proyecto
clean_project() {
    echo -e "${YELLOW}[INFO]${NC} Limpiando proyecto..."
    mvn clean
    echo -e "${GREEN}[SUCCESS]${NC} Proyecto limpiado exitosamente"
}

# Función para ver logs
view_logs() {
    echo -e "${YELLOW}[INFO]${NC} Mostrando logs en tiempo real..."
    echo "Presiona Ctrl+C para salir del seguimiento de logs"
    if [ -f "logs/cliente-service.log" ]; then
        tail -f logs/cliente-service.log
    else
        echo -e "${YELLOW}[WARNING]${NC} No se encontró el archivo de logs"
        echo -e "${YELLOW}[INFO]${NC} Los logs se crearán cuando la aplicación esté ejecutándose"
    fi
}

# Función para verificar estado
health_check() {
    echo -e "${YELLOW}[INFO]${NC} Verificando estado de la aplicación..."
    echo
    response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8082/api/v1/actuator/health 2>/dev/null)
    if [ "$response" = "200" ]; then
        echo -e "${GREEN}[SUCCESS]${NC} La aplicación está ejecutándose correctamente"
        curl -s http://localhost:8082/api/v1/actuator/health | jq . 2>/dev/null || curl -s http://localhost:8082/api/v1/actuator/health
    else
        echo -e "${YELLOW}[WARNING]${NC} La aplicación no está ejecutándose o no responde"
        echo -e "${YELLOW}[INFO]${NC} Asegúrate de que la aplicación esté iniciada en el puerto 8082"
    fi
}

# Función para construir imagen Docker
build_docker() {
    echo -e "${YELLOW}[INFO]${NC} Construyendo imagen Docker..."
    if [ ! -f "Dockerfile" ]; then
        echo -e "${YELLOW}[INFO]${NC} Creando Dockerfile..."
        cat > Dockerfile << EOF
FROM openjdk:17-jre-slim

LABEL maintainer="Alvaro Javier Medina Balboa <alvaro.medina.developer@gmail.com>"
LABEL description="Cliente Service - Microservicio de gestión de clientes"

# Crear usuario no-root
RUN addgroup --system spring && adduser --system spring --ingroup spring

# Crear directorio de trabajo
WORKDIR /app

# Copiar jar
COPY target/cliente-service-*.jar app.jar

# Cambiar propietario
RUN chown spring:spring /app/app.jar

# Cambiar a usuario no-root
USER spring:spring

# Exponer puerto
EXPOSE 8082

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8082/api/v1/actuator/health || exit 1

# Punto de entrada
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
EOF
    fi
    
    mvn clean package -DskipTests
    if [ $? -eq 0 ]; then
        docker build -t cliente-service:latest .
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}[SUCCESS]${NC} Imagen Docker construida exitosamente"
            echo -e "${YELLOW}[INFO]${NC} Para ejecutar: docker run -p 8082:8082 cliente-service:latest"
        else
            echo -e "${RED}[ERROR]${NC} Error al construir imagen Docker"
        fi
    else
        echo -e "${RED}[ERROR]${NC} Error al compilar el proyecto"
    fi
}

# Función principal
main() {
    print_header
    check_dependencies
    
    while true; do
        show_menu
        read -p "Selecciona una opción (0-10): " choice
        echo
        
        case $choice in
            1) install_dependencies ;;
            2) run_dev ;;
            3) run_test ;;
            4) run_unit_tests ;;
            5) run_integration_tests ;;
            6) generate_coverage ;;
            7) clean_project ;;
            8) view_logs ;;
            9) health_check ;;
            10) build_docker ;;
            0) 
                echo
                echo -e "${BLUE}================================================================${NC}"
                echo -e "${BLUE}            ¡Gracias por usar Cliente Service!${NC}"
                echo -e "${BLUE}================================================================${NC}"
                echo "Desarrollado por Alvaro Javier Medina Balboa"
                echo
                exit 0 
                ;;
            *) 
                echo -e "${RED}[ERROR]${NC} Opción inválida. Por favor, selecciona una opción válida."
                ;;
        esac
        
        echo
        read -p "Presiona Enter para continuar..."
        clear
    done
}

# Cambiar al directorio del script
cd "$(dirname "$0")"

# Ejecutar función principal
main