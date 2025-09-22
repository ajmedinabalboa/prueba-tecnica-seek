@echo off
echo ================================================================
echo           CLIENTE SERVICE - MICROSERVICIO DE CLIENTES
echo ================================================================
echo.

:: Verificar que Java está instalado
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Java no está instalado o no está en el PATH
    echo Por favor, instala Java 17 o superior
    pause
    exit /b 1
)

:: Verificar que Maven está instalado
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Maven no está instalado o no está en el PATH
    echo Por favor, instala Maven 3.6+ 
    pause
    exit /b 1
)

echo [INFO] Verificando dependencias...
echo.

:: Cambiar al directorio del proyecto
cd /d "%~dp0"

:: Mostrar menú de opciones
:menu
echo ================================================================
echo                        MENU DE OPCIONES
echo ================================================================
echo 1. Instalar dependencias (mvn clean install)
echo 2. Ejecutar en modo desarrollo (perfil dev)
echo 3. Ejecutar en modo testing (perfil test)
echo 4. Ejecutar tests unitarios
echo 5. Ejecutar tests de integración
echo 6. Generar reporte de cobertura
echo 7. Limpiar proyecto (mvn clean)
echo 8. Ver logs en tiempo real
echo 9. Verificar estado de la aplicación
echo 0. Salir
echo ================================================================
echo.

set /p choice="Selecciona una opción (0-9): "

if "%choice%"=="1" goto install
if "%choice%"=="2" goto run_dev
if "%choice%"=="3" goto run_test
if "%choice%"=="4" goto test_unit
if "%choice%"=="5" goto test_integration
if "%choice%"=="6" goto coverage
if "%choice%"=="7" goto clean
if "%choice%"=="8" goto logs
if "%choice%"=="9" goto health_check
if "%choice%"=="0" goto exit
goto invalid

:install
echo [INFO] Instalando dependencias...
mvn clean install -DskipTests
if %errorlevel% neq 0 (
    echo [ERROR] Error al instalar dependencias
    pause
    goto menu
)
echo [SUCCESS] Dependencias instaladas exitosamente
pause
goto menu

:run_dev
echo [INFO] Iniciando aplicación en modo desarrollo...
echo [INFO] URL: http://localhost:8082
echo [INFO] Swagger: http://localhost:8082/api/v1/swagger-ui.html
echo [INFO] Actuator: http://localhost:8082/api/v1/actuator/health
echo.
echo Presiona Ctrl+C para detener la aplicación
mvn spring-boot:run -Dspring-boot.run.profiles=dev
goto menu

:run_test
echo [INFO] Iniciando aplicación en modo testing...
echo [INFO] URL: http://localhost:8082
echo [INFO] Base de datos H2 en memoria será utilizada
echo.
echo Presiona Ctrl+C para detener la aplicación
mvn spring-boot:run -Dspring-boot.run.profiles=test
goto menu

:test_unit
echo [INFO] Ejecutando tests unitarios...
mvn test
if %errorlevel% neq 0 (
    echo [ERROR] Algunos tests fallaron
) else (
    echo [SUCCESS] Todos los tests pasaron exitosamente
)
pause
goto menu

:test_integration
echo [INFO] Ejecutando tests de integración...
mvn integration-test
if %errorlevel% neq 0 (
    echo [ERROR] Algunos tests de integración fallaron
) else (
    echo [SUCCESS] Todos los tests de integración pasaron
)
pause
goto menu

:coverage
echo [INFO] Generando reporte de cobertura...
mvn clean test jacoco:report
if %errorlevel% neq 0 (
    echo [ERROR] Error al generar reporte de cobertura
) else (
    echo [SUCCESS] Reporte generado en: target/site/jacoco/index.html
    echo ¿Deseas abrir el reporte? (s/n)
    set /p open="Respuesta: "
    if /i "%open%"=="s" start target\site\jacoco\index.html
)
pause
goto menu

:clean
echo [INFO] Limpiando proyecto...
mvn clean
echo [SUCCESS] Proyecto limpiado exitosamente
pause
goto menu

:logs
echo [INFO] Mostrando logs en tiempo real...
echo Presiona Ctrl+C para salir del seguimiento de logs
if exist "logs\cliente-service.log" (
    type logs\cliente-service.log
    echo.
    echo [INFO] Para seguimiento en tiempo real, use: tail -f logs\cliente-service.log
) else (
    echo [WARNING] No se encontró el archivo de logs
    echo [INFO] Los logs se crearán cuando la aplicación esté ejecutándose
)
pause
goto menu

:health_check
echo [INFO] Verificando estado de la aplicación...
echo.
curl -s http://localhost:8082/api/v1/actuator/health 2>nul
if %errorlevel% neq 0 (
    echo [WARNING] La aplicación no está ejecutándose o no responde
    echo [INFO] Asegúrate de que la aplicación esté iniciada en el puerto 8082
) else (
    echo.
    echo [SUCCESS] La aplicación está ejecutándose correctamente
)
echo.
pause
goto menu

:invalid
echo [ERROR] Opción inválida. Por favor, selecciona una opción válida.
pause
goto menu

:exit
echo.
echo ================================================================
echo            ¡Gracias por usar Cliente Service!
echo ================================================================
echo Desarrollado por Alvaro Javier Medina Balboa
echo.
exit /b 0