@echo off
echo [1/3] Actualizando desde GitHub...
git pull origin master

echo [2/3] Limpiando Docker...
docker-compose down

echo [3/3] Compilando y levantando...
docker-compose up -d --build

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ❌ ERROR: La compilacion ha fallado. Revisa el codigo de arriba.
) else (
    echo.
    echo ✅ Servidor listo y funcionando en http://localhost:8080
)
pause