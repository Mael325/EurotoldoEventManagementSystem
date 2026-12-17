@echo off
setlocal
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
  echo Instala Java de escritorio 17 o superior y vuelve a abrir este archivo.
  pause
  exit /b 1
)
start "" javaw -Deurotoldo.api.url=https://eurotoldo-api-demo.onrender.com -jar "%~dp0Eurotoldo.jar"
