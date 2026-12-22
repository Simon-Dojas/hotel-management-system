@echo off
setlocal
cd /d "%~dp0"
echo Recepcion: opcion 1, martina / Recep123!
docker compose run --rm --build hotel
if errorlevel 1 (
  echo Verifica que Docker Desktop este iniciado y el puerto 13306 libre.
  pause
  exit /b 1
)
