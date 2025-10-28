@echo off
echo ========================================
echo    TIENDA ONLINE - QUARKUS + MYSQL
echo ========================================
echo.

echo [1/4] Iniciando MySQL con Docker...
docker-compose -f docker-compose.dev.yml up -d mysql

echo.
echo [2/4] Esperando a que MySQL esté listo...
timeout /t 30 /nobreak > nul

echo.
echo [3/4] Compilando la aplicación...
call mvnw.cmd clean compile

echo.
echo [4/4] Iniciando la aplicación Quarkus...
echo.
echo La aplicación estará disponible en:
echo - http://localhost:8080
echo - http://localhost:8080/hello
echo - http://localhost:8080/auth/login
echo.
echo Usuario administrador:
echo - Email: admin@tienda.com
echo - Password: admin123
echo.
echo Presiona Ctrl+C para detener la aplicación
echo.

call mvnw.cmd quarkus:dev
