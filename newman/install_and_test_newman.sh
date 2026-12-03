#!/bin/bash

set -Eeuo pipefail

# ============================================================
# SysProtect - Newman Installation and Test Execution
# ============================================================

# ------------------------------------------------------------
# Load central configuration
# ------------------------------------------------------------

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

cd "$SCRIPT_DIR"

if [[ -f "$SCRIPT_DIR/config.sh" ]]; then
    source "$SCRIPT_DIR/config.sh"
fi

# Default configuration
POSTMAN_COLLECTION="${POSTMAN_COLLECTION:-SysProtect.postman_collection.json}"
POSTMAN_BASE_URL="${POSTMAN_BASE_URL:-http://localhost:8080}"

# Log configuration
LOG_FILE="$SCRIPT_DIR/newman_execucao.log"

# Capture complete terminal output
exec > >(tee "$LOG_FILE") 2>&1

echo
echo "============================================================"
echo "  SysProtect - Newman Installation and Tests"
echo "============================================================"
echo "Log file: $LOG_FILE"
echo

# ------------------------------------------------------------
# Resolve collection path
# ------------------------------------------------------------

if [[ "$POSTMAN_COLLECTION" != /* ]]; then
    POSTMAN_COLLECTION="$SCRIPT_DIR/$POSTMAN_COLLECTION"
fi

# ------------------------------------------------------------
# Load JWT_SECRET from repository .env
# ------------------------------------------------------------

if [[ -z "${JWT_SECRET:-}" && -f "$SCRIPT_DIR/../.env" ]]; then
    JWT_SECRET="$(
        grep -m 1 '^JWT_SECRET=' "$SCRIPT_DIR/../.env" |
        cut -d '=' -f 2- || true
    )"
fi

# Remove optional surrounding quotes
JWT_SECRET="${JWT_SECRET:-}"
JWT_SECRET="${JWT_SECRET%\"}"
JWT_SECRET="${JWT_SECRET#\"}"
JWT_SECRET="${JWT_SECRET%\'}"
JWT_SECRET="${JWT_SECRET#\'}"

# ------------------------------------------------------------
# 1. Check Node.js
# ------------------------------------------------------------

echo "[1/5] Checking Node.js installation..."

if ! command -v node >/dev/null 2>&1; then
    echo "[ERROR] Node.js was not found."
    echo "Please install Node.js: https://nodejs.org/"
    exit 1
fi

echo "[OK] Node.js detected: $(node -v)"
echo

# ------------------------------------------------------------
# 2. Check npm
# ------------------------------------------------------------

echo "[2/5] Checking npm installation..."

if ! command -v npm >/dev/null 2>&1; then
    echo "[ERROR] npm was not found."
    exit 1
fi

echo "[OK] npm detected: $(npm -v)"
echo

# ------------------------------------------------------------
# 3. Check Newman
# ------------------------------------------------------------

echo "[3/5] Checking Newman installation..."

if ! command -v newman >/dev/null 2>&1; then
    echo "Newman not found. Installing globally..."

    if ! npm install -g newman; then
        echo "[ERROR] Newman installation failed."
        echo "Check npm permissions and try again."
        exit 1
    fi
else
    echo "[OK] Newman is already installed."
fi

echo

# ------------------------------------------------------------
# 4. Validate Newman installation
# ------------------------------------------------------------

echo "[4/5] Validating Newman installation..."

if ! command -v newman >/dev/null 2>&1; then
    echo "[ERROR] Newman executable was not found."
    exit 1
fi

if ! newman --version; then
    echo "[ERROR] Newman validation failed."
    exit 1
fi

echo "[OK] Newman is ready."
echo

# ------------------------------------------------------------
# 5. Execute Postman collection
# ------------------------------------------------------------

echo "[5/5] Executing SysProtect Postman collection..."
echo

if [[ -z "$JWT_SECRET" ]]; then
    echo "[ERROR] JWT_SECRET is missing."
    echo "Configure JWT_SECRET in the environment or repository .env."
    exit 1
fi

if [[ ! -f "$POSTMAN_COLLECTION" ]]; then
    echo "[ERROR] Collection not found: $POSTMAN_COLLECTION"
    exit 1
fi

if ! newman run "$POSTMAN_COLLECTION" \
    --env-var "baseUrl=$POSTMAN_BASE_URL" \
    --env-var "jwtSecret=$JWT_SECRET"; then

    echo
    echo "[ERROR] Postman tests failed!"
    exit 1
fi

echo
echo "============================================================"
echo "  SUCCESS: All Postman tests passed!"
echo "  Log saved: $LOG_FILE"
echo "============================================================"
echo