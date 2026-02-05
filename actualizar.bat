@echo off
setlocal
cd /d %~dp0

echo Revisando cambios en GitHub...

:: 1. Traer información de lo que hay en la nube sin descargar nada todavía
git fetch origin main

:: 2. Comparar tu versión local con la de la nube
git rev-parse HEAD > temp_local.txt
git rev-parse origin/main > temp_remote.txt

set /p LOCAL=<temp_local.txt
set /p REMOTE=<temp_remote.txt

del temp_local.txt
del temp_remote.txt

:: 3. Si son distintos, descargar y reiniciar. Si son iguales, cerrar.
if "%LOCAL%" neq "%REMOTE%" (
    echo [DETECTADO] Hay cambios nuevos. Actualizando...
    git pull origin main
    docker-compose up -d --build
    echo Servidor actualizado con exito.
) else (
    echo [OK] No hay cambios. El servidor sigue corriendo.
)

:: No ponemos 'pause' para que la ventana se cierre sola si lo hace el programador de tareas