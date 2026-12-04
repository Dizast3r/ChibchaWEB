@echo off
REM Detiene ChibchaWeb. Los datos quedan guardados en el volumen de Docker.
cd /d "%~dp0"
docker compose down
pause
