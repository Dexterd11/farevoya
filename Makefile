ENV_FILE ?= .env.local
COMPOSE = docker compose --env-file $(ENV_FILE)

.PHONY: migrations start restart stop logs

migrations:
	$(COMPOSE) up -d postgres
	@echo "PostgreSQL is ready. Hibernate applies schema migrations when the application starts."

start:
	$(COMPOSE) up --build -d

restart:
	$(COMPOSE) down
	$(COMPOSE) up --build -d

stop:
	$(COMPOSE) down

logs:
	$(COMPOSE) logs -f search-service
