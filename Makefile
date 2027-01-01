PORT ?= 8080
COMPOSE := docker compose

.PHONY: help build demo test up down restart logs ps clean local-run

help:
	@echo "=========================================="
	@echo " FLOWERPOS (DE TAI 12) - LENH MAKE"
	@echo "=========================================="
	@echo "  make build      - Dong goi Docker & khoi chay toan bo (mac dinh cong 8080)"
	@echo "  make demo       - Reset DB H2 & nap lai toan bo du lieu demo moi (3 user + 10 san pham)"
	@echo "  make test       - Chay toan bo Unit Test (JUnit 5 + Mockito)"
	@echo "  make up         - Khoi chay container (khong build lai)"
	@echo "  make down       - Dung va xoa container"
	@echo "  make restart    - Khoi dong lai container"
	@echo "  make logs       - Xem log ung dung"
	@echo "  make ps         - Kiem tra trang thai container"
	@echo "  make clean      - Xoa container, image va thu muc target/"
	@echo "  make local-run  - Chay truc tiep bang Maven (khong qua Docker)"
	@echo "=========================================="
	@echo " Doi cong: make build PORT=9090"

build:
	@echo "[1/3] Dung container cu neu co..."
	@$(COMPOSE) down --remove-orphans || true
	@echo "[2/3] Build Docker image & khoi chay container tai cong $(PORT)..."
	@PORT=$(PORT) $(COMPOSE) up -d --build
	@echo "[3/3] Kiem tra trang thai:"
	@$(COMPOSE) ps
	@echo "=========================================="
	@echo " HOAN TAT! Truy cap: http://localhost:$(PORT)"
	@echo " Tai khoan demo: admin/123 | staff1/123 | staff2/123"
	@echo " Xem log: make logs"
	@echo "=========================================="

demo:
	@echo "[DEMO] Dang xoa DB cu de nap lai du lieu mau day du..."
	@$(COMPOSE) down --remove-orphans || true
	@rm -rf ./data
	@PORT=$(PORT) $(COMPOSE) up -d --build
	@echo "=========================================="
	@echo " DA NAP DU LIEU DEMO! (3 tai khoan, 10 san pham hoa & qua tang)"
	@echo " Truy cap: http://localhost:$(PORT)"
	@echo " Quan ly : admin / 123"
	@echo " Nhan vien: staff1 / 123, staff2 / 123"
	@echo "=========================================="

test:
	@echo "[TEST] Dang chay Unit Test..."
	@mvn test

up:
	@PORT=$(PORT) $(COMPOSE) up -d
	@$(COMPOSE) ps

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
