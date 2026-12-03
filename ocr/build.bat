@echo off
setlocal EnableExtensions

pushd "%~dp0" || exit /b 1

set "DOCKERHUB_USERNAME=loesterbotelho"
set "IMAGE_NAME=sysprotect-ocr"
set "IMAGE=%DOCKERHUB_USERNAME%/%IMAGE_NAME%"
set "VERSION=v1.0.0"

set "DEV_TAG=%VERSION%-dev"
set "PRD_TAG=%VERSION%-prd"

echo.
echo ==========================================
echo SysProtect OCR - Docker Build and Push
echo ==========================================
echo.

echo Building OCR Docker image...

docker build ^
    --pull ^
    -t "%IMAGE%:%DEV_TAG%" ^
    -t "%IMAGE%:%PRD_TAG%" ^
    -t "%IMAGE%:latest" ^
    .

if errorlevel 1 goto :error

echo.
echo Validating Uvicorn installation...

docker run --rm --entrypoint python "%IMAGE%:%DEV_TAG%" -m uvicorn --version

if errorlevel 1 goto :error

echo.
echo Validating Tesseract installation...

docker run --rm --entrypoint tesseract "%IMAGE%:%DEV_TAG%" --list-langs

if errorlevel 1 goto :error

echo.
echo Logging in to Docker Hub...

docker login

if errorlevel 1 goto :error

echo.
echo Pushing development image...

docker push "%IMAGE%:%DEV_TAG%"

if errorlevel 1 goto :error

echo.
echo Pushing production image...

docker push "%IMAGE%:%PRD_TAG%"

if errorlevel 1 goto :error

echo.
echo Pushing latest image...

docker push "%IMAGE%:latest"

if errorlevel 1 goto :error

echo.
echo ==========================================
echo Build and Push completed successfully!
echo ==========================================
echo.
echo Published images:
echo.
echo %IMAGE%:%DEV_TAG%
echo %IMAGE%:%PRD_TAG%
echo %IMAGE%:latest
echo.

popd
pause
exit /b 0

:error
echo.
echo ==========================================
echo ERROR: Build, validation or push failed.
echo ==========================================
echo.

popd
pause
exit /b 1