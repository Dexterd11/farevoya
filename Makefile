ENV_FILE ?= deployment/.env
DEV_COMPOSE = docker compose --env-file $(ENV_FILE) -f deployment/docker-compose.dev.yml
PROD_COMPOSE = docker compose --env-file deployment/.env -f deployment/docker-compose.prod.yml
SERVICE ?= search-service
SERVICES = search-service chat-adapter conversation-service monitoring-service smm-adapter user-service deals-service notification-service

.PHONY: start start-service start-search restart stop logs migrations clean service-build service-test service-docker build-all test-all docker-all frontend-build

start:
	$(DEV_COMPOSE) up --build -d

start-service:
	$(DEV_COMPOSE) up --build -d $(SERVICE)

start-search: SERVICE=search-service
start-search: start-service

restart:
	$(DEV_COMPOSE) down
	$(DEV_COMPOSE) up --build -d

stop:
	$(DEV_COMPOSE) down

logs:
	$(DEV_COMPOSE) logs -f $(SERVICE)

migrations:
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
