PORT ?= 8080
COMPOSE := docker compose

.PHONY: help build demo test up down restart logs ps clean local-run info

help:
	@echo "=============================================================="
	@echo "  FLOWERPOS (DE TAI 12) - QUAN LY CUA HANG HOA & QUA TANG"
	@echo "  Nhom 3: Tran Van Nam | Pham Quang Tung | Pham Nguyen Minh Tan"
	@echo "=============================================================="
	@echo "  make build      - Dong goi Docker & khoi chay (mac dinh cong $(PORT))"
	@echo "  make demo       - Reset DB H2 & nap 5 user + 30 san pham + 5 don mau"
	@echo "  make test       - Chay toan bo Unit Test (JUnit 5 + Mockito)"
	@echo "  make info       - Hien thi thong tin URL, tai khoan & chuc nang"
	@echo "  make logs       - Xem log ung dung"
	@echo "  make down       - Dung va xoa container"
	@echo "  make clean      - Xoa container, image, target/ va data/"
	@echo "  make local-run  - Chay truc tiep bang Maven (khong qua Docker)"
	@echo "=============================================================="

info:
	@echo "=============================================================="
	@echo "  DE TAI 12: QUAN LY CUA HANG HOA VA QUA TANG (SALESPOINT 11)"
	@echo "--------------------------------------------------------------"
	@echo "  URL truy cap   : http://localhost:$(PORT)"
	@echo "  Dang nhap      : http://localhost:$(PORT)/login"
	@echo "  Danh sach hoa  : http://localhost:$(PORT)/catalog"
	@echo "  Gio hang       : http://localhost:$(PORT)/cart"
	@echo "  Lich su don    : http://localhost:$(PORT)/orders"
	@echo "  Ton kho (EX-03): http://localhost:$(PORT)/inventory"
	@echo "  H2 Console     : http://localhost:$(PORT)/h2-console"
	@echo "--------------------------------------------------------------"
	@echo "  TAI KHOAN DEMO :"
	@echo "    - Quan ly    : admin / 123, manager2 / 123  (Role: MANAGER)"
	@echo "    - Nhan vien  : staff1, staff2, staff3 / 123 (Role: STAFF)"
	@echo "--------------------------------------------------------------"
	@echo "  DU LIEU MAU    : 30 SP (7 SP sap het <= 5, 3 SP ngung ban) + 5 don hang"
	@echo "  TAI LIEU DOC   : docs/GIAI_THICH_TOAN_BO_DU_AN.md"
	@echo "=============================================================="

build:
	@echo "[1/3] Dung container cu neu co..."
	@$(COMPOSE) down --remove-orphans || true
	@echo "[2/3] Build Docker image & khoi chay container tai cong $(PORT)..."
	@PORT=$(PORT) $(COMPOSE) up -d --build
	@echo "[3/3] Kiem tra trang thai:"
	@$(COMPOSE) ps
	@$(MAKE) --no-print-directory info PORT=$(PORT)

demo:
	@echo "[DEMO] Dang xoa DB cu de nap lai du lieu mau day du..."
	@$(COMPOSE) down --remove-orphans || true
	@rm -rf ./data
	@PORT=$(PORT) $(COMPOSE) up -d --build
	@$(MAKE) --no-print-directory info PORT=$(PORT)

test:
	@echo "[TEST] Dang chay Unit Test..."
	@mvn test

up:
	@PORT=$(PORT) $(COMPOSE) up -d
	@$(COMPOSE) ps
	@$(MAKE) --no-print-directory info PORT=$(PORT)

down:
	@$(COMPOSE) down --remove-orphans

restart:
	@$(COMPOSE) restart

logs:
	@$(COMPOSE) logs -f

ps:
	@$(COMPOSE) ps

clean:
	@$(COMPOSE) down --rmi local --remove-orphans || true
	@rm -rf target/ ./data

local-run:
	@chmod +x auto_fix_and_build.sh
	@./auto_fix_and_build.sh
