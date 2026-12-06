@echo off
cd /d "%~dp0.."
if not exist "Zelda.jar" (
    echo No esta Zelda.jar. Ejecuta scripts\compilar.bat primero.
    pause
    exit /b 1
)
java -jar "Zelda.jar"
if errorlevel 1 pause
