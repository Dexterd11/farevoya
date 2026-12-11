# Farevoya Platform

Farevoya is a Kotlin/Spring Boot flight discovery platform with a Next.js frontend. The current MVP focuses on reliable flight search through Ignav, normalized results, airport and airline lookup, and local Docker-based development.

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
| `ai-service` | Structured natural-language flight interpretation | None |
| `affiliate-service` | Provider-specific booking affiliate links | None |
| `smm-adapter` | Instagram, Threads, and X publishing | PostgreSQL |
| `notification-service` | Notification routing and delivery tracking | PostgreSQL |
| `web-app` | Customer-facing website | None directly |

Each Kotlin service owns its Gradle build, configuration, migrations, tests, Dockerfile, and deployment image. Services use REST/RestClient for synchronous calls and Kafka for events. No service accesses another service's database.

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

For the search MVP only, start the required path with:

```bash
make start-search
```

The search service requires `IGNAV_API_KEY`, `IGNAV_BASE_URL`, and `IGNAV_MARKET`. Copy `.env.example` to `.env` and provide those values before starting the stack. Airport and airline reference data is imported from `importData/airport-codes.csv` and `importData/iata_airlines.csv` when the search database is empty.

## Search Service API

The public development route is exposed through Nginx at `/api/search/v1`. The service itself listens on `/api/v1`.

Search flights:

```http
POST /api/search/v1/searches
Content-Type: application/json

{
  "origin": "SFO",
  "destination": "JFK",
  "departureDate": "2027-01-07",
  "returnDate": "2027-01-14",
  "adults": 1,
  "cabinClass": "ECONOMY",
  "directOnly": false,
  "maxStops": 1,
  "page": 1,
  "pageSize": 20
}
```

Search responses are normalized and processed by filtering invalid offers, removing duplicate itinerary/fare combinations, ranking by price, duration, and stops, and returning pagination metadata and aggregations by source, airline, and stop count.

Lookup endpoints:

```text
GET /api/search/v1/airports?query=san&limit=8
GET /api/search/v1/airlines?query=delta&limit=8
```

Search results are cached in Redis for five minutes by default and marked with `cached: true` when served from cache. Ignav calls use bounded per-attempt and total timeouts, retries for transient failures with `Retry-After` support, and rate limiting. These settings are configurable through `SEARCH_CACHE_TTL`, `IGNAV_CONNECT_TIMEOUT`, `IGNAV_READ_TIMEOUT`, `IGNAV_TOTAL_TIMEOUT`, `IGNAV_MAX_ATTEMPTS`, `IGNAV_RETRY_BACKOFF`, and `IGNAV_REQUESTS_PER_SECOND`.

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
make start-search
make logs-service SERVICE=search-service
make connect-db DB=search_db
make build-all
make test-all
make stop
```

The search-service test suite includes validation corner cases, result processing, cache-hit behavior, and fixture-backed Ignav HTTP contract tests covering response mapping, retries, and timeouts.

Telegram and WhatsApp messages are handled by `chat-adapter` through `/api/chat/v1/webhooks/telegram` and `/api/chat/v1/webhooks/whatsapp`. Configure the relevant channel credentials, register the provider webhook, and use `/search SFO JFK 2027-01-07`. The adapter stores incomplete chat sessions in Redis, validates airport existence through search-service before searching, and sends a formatted result summary back to the chat.
Open the repository root in IntelliJ IDEA and import the root `build.gradle.kts`. IDEA will load the six remaining Kotlin services as Gradle subprojects. Build and test services from the root Gradle project or with the service-specific wrapper where available.

## Production

Set production secrets in `deployment/.env` and run:

```bash
deployment/scripts/deploy.sh
```

Backups and restores are available through `deployment/scripts/backup.sh` and `deployment/scripts/restore.sh`.

## Technology

Kotlin, Spring Boot, REST, RestClient, Kafka, PostgreSQL, Flyway, Redis, JUnit, Mockito, Docker Compose, Nginx, Prometheus, Grafana, OpenTelemetry, GitHub Actions, and Hetzner.
