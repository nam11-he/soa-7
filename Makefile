PORT ?= 9090
COMPOSE := docker compose

.PHONY: help check build demo test up down restart logs ps clean info

help:
	@echo "=============================================================="
	@echo "  FLOWERPOS (DE TAI 12) - QUAN LY CUA HANG HOA & QUA TANG"
	@echo "  Nhom 3: Tran Van Nam | Pham Quang Tung | Pham Nguyen Minh Tan"
	@echo "=============================================================="
	@echo "  make check      - Kiem tra moi truong"
	@echo "  make demo       - Reset DB H2 & nap du lieu mau (cong $(PORT))"
	@echo "  make build      - Dong goi Docker & khoi chay"
	@echo "  make test       - Chay Unit Test (JUnit 5)"
	@echo "  make down       - Dung container"
	@echo "=============================================================="

check:
	@chmod +x check_and_setup.sh
	@PORT=$(PORT) ./check_and_setup.sh

demo: check
	@$(COMPOSE) down --remove-orphans || true
	@rm -rf ./data
	@PORT=$(PORT) $(COMPOSE) up -d --build
	@$(MAKE) --no-print-directory info PORT=$(PORT)

build: check
	@$(COMPOSE) down --remove-orphans || true
	@PORT=$(PORT) $(COMPOSE) up -d --build
	@$(COMPOSE) ps

test:
	@mvn test

up:
	@PORT=$(PORT) $(COMPOSE) up -d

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

info:
	@echo "  URL truy cap   : http://localhost:$(PORT)/catalog"
	@echo "  Dang nhap      : http://localhost:$(PORT)/login"
	@echo "  Gio hang / POS : http://localhost:$(PORT)/cart"
	@echo "  Don hang       : http://localhost:$(PORT)/orders"
	@echo "  Ton kho (EX-03): http://localhost:$(PORT)/inventory"
	@echo "  Tai khoan demo : admin, staff1..4, khach1..8 (Mat khau: 123)"
