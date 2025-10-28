Write-Host "========================================" -ForegroundColor Cyan
Write-Host "    TIENDA ONLINE - QUARKUS + MYSQL" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/4] Iniciando MySQL con Docker..." -ForegroundColor Yellow
docker-compose -f docker-compose.dev.yml up -d mysql

Write-Host ""
Write-Host "[2/4] Esperando a que MySQL esté listo..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host ""
Write-Host "[3/4] Compilando la aplicación..." -ForegroundColor Yellow
& .\mvnw.cmd clean compile

Write-Host ""
Write-Host "[4/4] Iniciando la aplicación Quarkus..." -ForegroundColor Yellow
Write-Host ""
Write-Host "La aplicación estará disponible en:" -ForegroundColor Green
Write-Host "- http://localhost:8080" -ForegroundColor White
Write-Host "- http://localhost:8080/hello" -ForegroundColor White
Write-Host "- http://localhost:8080/auth/login" -ForegroundColor White
Write-Host ""
Write-Host "Usuario administrador:" -ForegroundColor Green
Write-Host "- Email: admin@tienda.com" -ForegroundColor White
Write-Host "- Password: admin123" -ForegroundColor White
Write-Host ""
Write-Host "Presiona Ctrl+C para detener la aplicación" -ForegroundColor Red
Write-Host ""

& .\mvnw.cmd quarkus:dev
