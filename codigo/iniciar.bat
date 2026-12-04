@echo off
REM Levanta ChibchaWeb (base de datos, backend y frontend) con Docker Compose.
REM Requiere Docker Desktop abierto. El registro queda en arranque.log
cd /d "%~dp0"
echo Iniciando ChibchaWeb con Docker... (la primera vez tarda varios minutos)
docker compose up --build -d > arranque.log 2>&1
if errorlevel 1 (
  echo Hubo un error. Revisa arranque.log
  type arranque.log
  pause
  exit /b 1
)
docker compose ps >> arranque.log 2>&1
echo Listo. Abriendo http://localhost:5173
start http://localhost:5173
