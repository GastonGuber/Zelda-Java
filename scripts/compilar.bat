@echo off
cd /d "%~dp0.."
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0compilar.ps1"
if errorlevel 1 (
    echo.
    echo No se pudo generar Zelda.jar.
    pause
    exit /b 1
)
echo.
echo Zelda.jar generado. Podes abrirlo con scripts\ejecutar.bat o con: java -jar Zelda.jar
pause
