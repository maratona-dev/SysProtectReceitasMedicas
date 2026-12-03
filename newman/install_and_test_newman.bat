@echo off
setlocal EnableExtensions

pushd "%~dp0" || exit /b 1

REM ============================================================
REM SysProtect - Newman Installation and Test Execution
REM ============================================================

if exist "%~dp0config.bat" call "%~dp0config.bat"

if not defined POSTMAN_COLLECTION set "POSTMAN_COLLECTION=SysProtect.postman_collection.json"
if not defined POSTMAN_BASE_URL (
    if defined GITHUB_ACTIONS (
        set "POSTMAN_BASE_URL=http://backend:8080"
    ) else (
        set "POSTMAN_BASE_URL=http://localhost:8080"
    )
)
if not defined LOG_FILE set "LOG_FILE=%~dp0newman_execucao_%RANDOM%.log"

echo.
echo ============================================================
echo   SysProtect - Newman Installation and Tests
echo ============================================================
echo.

REM ------------------------------------------------------------
REM 1. Check Node.js
REM ------------------------------------------------------------

echo [1/5] Checking Node.js installation...

node -v >nul 2>&1

if errorlevel 1 (
    echo [ERROR] Node.js was not found.
    echo Please install Node.js: https://nodejs.org/
    goto :error
)

echo [OK] Node.js detected.
node -v

echo.

REM ------------------------------------------------------------
REM 2. Check npm
REM ------------------------------------------------------------

echo [2/5] Checking npm installation...

call npm -v >nul 2>&1

if errorlevel 1 (
    echo [ERROR] npm was not found.
    goto :error
)

echo [OK] npm detected.
call npm -v

echo.

REM ------------------------------------------------------------
REM 3. Check Newman
REM ------------------------------------------------------------

echo [3/5] Checking Newman installation...

call newman --version >nul 2>&1

if errorlevel 1 (
    echo Newman not found. Installing globally...

    call npm install -g newman

    if errorlevel 1 (
        echo [ERROR] Newman installation failed.
        goto :error
    )
) else (
    echo [OK] Newman is already installed.
)

echo.

REM ------------------------------------------------------------
REM 4. Validate Newman installation
REM ------------------------------------------------------------

echo [4/5] Validating Newman installation...

call newman --version

if errorlevel 1 (
    echo [ERROR] Newman validation failed.
    goto :error
)

echo [OK] Newman is ready.
echo.

REM ------------------------------------------------------------
REM 5. Execute Postman collection
REM ------------------------------------------------------------

echo [5/5] Executing SysProtect Postman collection...
echo Target URL: %POSTMAN_BASE_URL%
echo.

if not exist "%~dp0%POSTMAN_COLLECTION%" (
    echo [ERROR] Collection not found: %~dp0%POSTMAN_COLLECTION%
    goto :error
)

REM Resolve JWT_SECRET from env/config.bat, running Compose container, or Compose config
if not defined JWT_SECRET_BASE64 (
    for /f "usebackq delims=" %%A in (`powershell -NoProfile -Command "$project = '%~dp0..'; $file = '%~dp0..\docker-compose.yml'; $secret = $env:JWT_SECRET; if (-not $secret) { $id = docker compose --project-directory $project -f $file ps -q backend 2>$null | Select-Object -First 1; if ($id) { $items = docker inspect --format '{{range .Config.Env}}{{println .}}{{end}}' $id 2>$null; $line = $items | Where-Object { $_ -match '^JWT_SECRET=' } | Select-Object -First 1; if ($line) { $secret = $line.Substring('JWT_SECRET='.Length) } } }; if (-not $secret) { $cfg = docker compose --project-directory $project -f $file config --format json 2>$null | ConvertFrom-Json; if ($cfg -and $cfg.services.backend.environment) { $envObj = $cfg.services.backend.environment; if ($envObj -is [System.Collections.IDictionary] -or $envObj.PSObject.Properties.Match('JWT_SECRET').Count -gt 0) { $secret = [string]$envObj.JWT_SECRET } } }; if ($secret) { $b = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($secret)).TrimEnd('='); [Console]::Write($b.Replace('+','-').Replace('/','_')) }"`) do set "JWT_SECRET_BASE64=%%A"
)

if not defined JWT_SECRET_BASE64 (
    echo [ERROR] JWT_SECRET is missing.
    echo Configure JWT_SECRET in config.bat or make the Compose API configuration available.
    goto :error
)

echo Log file: %LOG_FILE%
echo.

set "NEWMAN_EXIT_CODE=1"
call newman run "%~dp0%POSTMAN_COLLECTION%" --env-var "baseUrl=%POSTMAN_BASE_URL%" --env-var "jwtSecretBase64=%JWT_SECRET_BASE64%" > "%LOG_FILE%" 2>&1

if not exist "%LOG_FILE%" (
    echo [ERROR] Newman could not create its log file.
    goto :error
)

set "NEWMAN_EXIT_CODE=%ERRORLEVEL%"

REM Display complete execution log
type "%LOG_FILE%"

if not "%NEWMAN_EXIT_CODE%"=="0" (
    echo.
    echo [ERROR] Postman tests failed!
    echo Log saved: %LOG_FILE%
    goto :error
)

echo.
echo ============================================================
echo   SUCCESS: All Postman tests passed!
echo   Log saved: %LOG_FILE%
echo ============================================================
echo.

popd
endlocal
pause
exit /b 0

:error
echo.
echo ============================================================
echo   ERROR: Installation or test execution failed!
echo ============================================================
echo.

popd
endlocal
pause
exit /b 1