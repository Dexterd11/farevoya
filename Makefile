ENV_FILE ?= .env
DEV_COMPOSE = docker compose --env-file $(ENV_FILE)
PROD_COMPOSE = docker compose --env-file deployment/.env -f deployment/docker-compose.prod.yml
SERVICE ?= search-service
DB ?= search_db
SERVICES = search-service chat-adapter conversation-service monitoring-service smm-adapter user-service deals-service notification-service

.PHONY: check-env connect-db start start-service start-search restart stop logs logs-service logs-search migrations clean service-build service-test service-docker build-all test-all docker-all frontend-build

check-env:
	@test -f "$(ENV_FILE)" || (printf 'Missing %s. Run: cp .env.example %s\n' "$(ENV_FILE)" "$(ENV_FILE)" >&2; exit 1)

connect-db: check-env
	$(DEV_COMPOSE) exec postgres sh -c 'exec psql -U "$$POSTGRES_USER" -d "$(DB)"'

start: check-env
	$(DEV_COMPOSE) up --build -d

start-service: check-env
	$(DEV_COMPOSE) up --build -d $(SERVICE)

start-search: check-env
	$(DEV_COMPOSE) up --build -d search-service web-app nginx

restart: check-env
	$(DEV_COMPOSE) down
	$(DEV_COMPOSE) up --build -d

stop: check-env
	$(DEV_COMPOSE) down

logs: check-env
	$(DEV_COMPOSE) logs -f $(SERVICE)

logs-service: check-env
	$(DEV_COMPOSE) logs -f $(SERVICE)

logs-search: SERVICE=search-service
logs-search: logs-service

migrations: check-env
	$(DEV_COMPOSE) up -d postgres
	@echo "Flyway migrations run when each service starts against its logical database."

clean:
	@for service in $(SERVICES); do ./services/$$service/gradlew -p services/$$service clean --no-daemon; done
	rm -rf .gradle .kotlin .idea frontend/web-app/.next frontend/web-app/node_modules

service-build:
	./services/$(SERVICE)/gradlew -p services/$(SERVICE) clean build --no-daemon

service-test:
	./services/$(SERVICE)/gradlew -p services/$(SERVICE) test --no-daemon

service-docker:
	docker build --tag farevoya/$(SERVICE):local services/$(SERVICE)

build-all:
	@for service in $(SERVICES); do ./services/$$service/gradlew -p services/$$service clean build --no-daemon; done

test-all:
	@for service in $(SERVICES); do ./services/$$service/gradlew -p services/$$service test --no-daemon; done

docker-all:
	@for service in $(SERVICES); do docker build --tag farevoya/$$service:local services/$$service; done

frontend-build:
	docker build --tag farevoya/web-app:local frontend/web-app
