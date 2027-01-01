PORT ?= 8080
COMPOSE := docker compose

.PHONY: help build up down restart logs ps clean local-run

help:
	@echo "=========================================="
	@echo " FLOWERPOS (DE TAI 12) - LENH MAKE"
	@echo "=========================================="
	@echo "  make build      - Dong goi Docker & khoi chay toan bo (mac dinh cong 8080)"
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
	@echo " Xem log: make logs"
	@echo "=========================================="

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
	@rm -rf target/

local-run:
	@chmod +x auto_fix_and_build.sh
	@./auto_fix_and_build.sh
