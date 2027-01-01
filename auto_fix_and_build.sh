#!/usr/bin/env bash
set -e

echo "=============================================================="
echo " AUTO FIX & BUILD - FLOWERPOS (DE TAI 12)"
echo "=============================================================="

if ! command -v java &> /dev/null; then
    echo "[THIEU] Chua cai Java."
    exit 1
fi
echo "[OK] Java: $(java -version 2>&1 | head -n 1)"

if ! command -v mvn &> /dev/null; then
    echo "[THIEU] Chua cai Maven."
    exit 1
fi
echo "[OK] Maven: $(mvn -version | head -n 1)"

PORT=8080
if command -v ss &> /dev/null && ss -tulpn 2>/dev/null | grep -q ":8080 "; then
    PORT=9090
    echo "[FIX] Cong 8080 dang ban -> tu dong chuyen sang cong $PORT"
fi

mvn clean test
echo "=============================================================="
echo " Khoi chay tai: http://localhost:$PORT"
echo " Tai khoan demo: admin/123 | staff1/123 | staff2/123"
echo "=============================================================="
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=$PORT
