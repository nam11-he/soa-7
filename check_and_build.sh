#!/usr/bin/env bash
set -e

echo "=========================================="
echo " KIEM TRA MOI TRUONG TRUOC KHI BUILD"
echo "=========================================="

# 1. Kiem tra Java (can Java 17+)
if ! command -v java &> /dev/null; then
    echo "[THIEU] Chua cai dat Java (can JDK 17+)."
    echo " -> Ubuntu/Debian: sudo apt update && sudo apt install -y openjdk-17-jdk"
    exit 1
else
    JAVA_VER=$(java -version 2>&1 | head -n 1)
    echo "[OK] Java: $JAVA_VER"
fi

# 2. Kiem tra Maven
if ! command -v mvn &> /dev/null; then
    echo "[THIEU] Chua cai dat Maven."
    echo " -> Ubuntu/Debian: sudo apt update && sudo apt install -y maven"
    exit 1
else
    MVN_VER=$(mvn -version | head -n 1)
    echo "[OK] Maven: $MVN_VER"
fi

# 3. Kiem tra ket noi toi kho Salespoint Maven 11.0.0
echo "[CHECK] Dang kiem tra ket noi kho Salespoint..."
if curl -sSfI "https://www.st.inf.tu-dresden.de/SalesPoint/repository" >/dev/null 2>&1; then
    echo "[OK] Ket noi duoc kho Maven TU Dresden."
else
    echo "[CANH BAO] Khong ket noi duoc https://www.st.inf.tu-dresden.de/SalesPoint/repository"
    echo " -> Kiem tra lai mang hoac thu doi https sang http trong pom.xml neu can."
fi

# 4. Kiem tra port 8080
if command -v ss &> /dev/null; then
    if ss -tulpn 2>/dev/null | grep -q ":8080 "; then
        echo "[CANH BAO] Cong 8080 dang bi chiem. Doi server.port trong src/main/resources/application.properties neu can."
    else
        echo "[OK] Cong 8080 dang ranh."
    fi
fi

# 5. Tai dependency con thieu va build thu
echo "[BUILD] Dang tai dependency (salespoint-framework 11.0.0) va kiem tra bien dich..."
mvn dependency:resolve -U
mvn clean test-compile

echo "=========================================="
echo " HOAN TAT! Ban co the chay: mvn spring-boot:run"
echo "=========================================="
