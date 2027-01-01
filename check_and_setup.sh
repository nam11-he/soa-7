#!/usr/bin/env bash
set -e
echo "=== KIEM TRA MOI TRUONG CHAY FLOWERPOS ==="
check_cmd() { command -v "$1" >/dev/null 2>&1; }
if check_cmd docker && docker compose version >/dev/null 2>&1; then
    echo "[OK] Docker & Docker Compose da san sang."
else
    echo "[THIEU] Chua co Docker Compose."
fi
PORT_CHECK=${PORT:-9090}
if ss -tuln 2>/dev/null | grep -q ":${PORT_CHECK} "; then
    echo "[CANH BAO] Cong ${PORT_CHECK} dang duoc su dung!"
else
    echo "[OK] Cong ${PORT_CHECK} dang trong."
fi
echo "==========================================="
