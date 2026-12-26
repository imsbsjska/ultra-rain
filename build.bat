@echo off
cd /d "%~dp0"
call gradlew.bat build > build-log.txt 2>&1
if errorlevel 1 (echo Build failed. Send build-log.txt) else (echo Done: build\libs\rain-1.0.0+26.2.jar)
pause
