@echo off

set IMAGE=loesterbotelho/tesseract
set VERSION=1.0.0

echo Building Docker image...
docker build -t %IMAGE%:%VERSION% -t %IMAGE%:latest .

if errorlevel 1 exit /b 1

echo Pushing Docker image...
docker push %IMAGE%:%VERSION%

if errorlevel 1 exit /b 1

docker push %IMAGE%:latest

if errorlevel 1 exit /b 1

echo Build and Push completed successfully!
pause