# Farevoya Platform

Farevoya is a Kotlin/Spring Boot hexagonal microservice platform with a Next.js frontend.

## Repository Layout

```text
services/       Kotlin microservices, independently built and deployed
frontend/       Next.js customer application
contracts/      OpenAPI and Kafka event contracts
infrastructure/ PostgreSQL, Redis, Kafka, Nginx, Prometheus, Grafana, Terraform
deployment/     Development/production Compose and operational scripts
docs/           Architecture, requirements, API, and ADR documentation
```

## Services

| Application | Responsibility | Storage |
| --- | --- | --- |
| `search-service` | Flight aggregation and supplier integrations | PostgreSQL, Redis |
| `chat-adapter` | Telegram, WhatsApp, and other messengers | PostgreSQL if needed |
| `conversation-service` | AI, conversation context, and search interpretation | PostgreSQL, Redis |
| `monitoring-service` | Scheduled searches and price alerts | PostgreSQL |
| `smm-adapter` | Instagram, Threads, and X publishing | PostgreSQL |
| `user-service` | Accounts and preferences | PostgreSQL |
| `deals-service` | Automated flight deal discovery | PostgreSQL |
| `notification-service` | Notification routing and delivery tracking | PostgreSQL |
| `web-app` | Customer-facing website | None directly |

Each Kotlin service owns its Gradle build, configuration, migrations, tests, Dockerfile, and deployment image. Services use REST/WebClient for synchronous calls and Kafka for events. No service accesses another service's database.

## Local Development

Create the root local environment file and fill it with local-only values:

```bash
cp .env.example .env
```

Start the development stack with the same environment file used by local IDE runs:

```bash
docker compose --env-file .env up --build -d
```

Only Nginx is intended to be public. Development infrastructure exposes PostgreSQL (`5432`), Redis (`6379`), Kafka (`9092`), Prometheus (`9090`), and Grafana (`3000`) for local debugging.

To run one service directly from IntelliJ IDEA, install and enable the EnvFile plugin, add the repository root `.env` to the run configuration's EnvFile entries, and select the service's Spring Boot main class. The service-specific database URL in `.env` is then loaded into the same process environment as it is in Compose.

Useful commands:

```bash
./gradlew buildAll
./gradlew testAll
./gradlew cleanAll
make service-build SERVICE=search-service
make service-test SERVICE=search-service
make service-docker SERVICE=search-service
make start-service SERVICE=search-service
make logs-service SERVICE=search-service
make build-all
make test-all
make stop
```

The search-service test suite includes validation corner cases, result processing, cache-hit behavior, and fixture-backed Ignav HTTP contract tests covering response mapping, retries, and timeouts.

Telegram and WhatsApp messages are handled by `chat-adapter` through `/api/chat/v1/webhooks/telegram` and `/api/chat/v1/webhooks/whatsapp`. Configure the relevant channel credentials, register the provider webhook, and use `/search SFO JFK 2027-01-07`. The adapter calls the internal search service and sends a formatted result summary back to the chat.
Open the repository root in IntelliJ IDEA and import the root `build.gradle.kts`. IDEA will load all eight Kotlin services as Gradle subprojects. Each service can still be opened and built independently through its own `gradlew` and `settings.gradle.kts`.

## Production

Set production secrets in `deployment/.env` and run:

```bash
deployment/scripts/deploy.sh
```

Backups and restores are available through `deployment/scripts/backup.sh` and `deployment/scripts/restore.sh`. Terraform modules for Hetzner are kept under `infrastructure/terraform`.

## Technology

Kotlin, Spring Boot, REST, WebClient, Kafka, PostgreSQL, Flyway, Redis, JUnit, Mockito, Testcontainers, Docker Compose, Nginx, Prometheus, Grafana, OpenTelemetry, GitHub Actions, and Hetzner.
