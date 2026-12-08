# Farevoya

Microservices-ready flight platform with a Kotlin Spring Boot `search-service`, PostgreSQL, Nginx, Docker Compose, and a Postman collection.

See [`services/README.md`](services/README.md) for the service boundaries and responsibilities.

## Requirements

- Java 17+
- Docker and Docker Compose

## Local Development

Run the application with the local PostgreSQL service:

```bash
cp .env.local.example .env.local
docker compose --env-file .env.local up --build
```

The API is available at `http://localhost:8080` and the Nginx proxy at the configured `NGINX_PORT`.

Common commands are available through `make`:

```bash
make start
make migrations
make restart
make stop
make logs
```

The `migrations` target starts PostgreSQL. Hibernate applies the current schema migrations when the `search-service` starts.

Import `postman/Farevoya.postman_collection.json` into Postman to try the sample endpoints.

## CI/CD

GitHub Actions runs `./gradlew clean build --no-daemon` on pull requests and pushes. The test job starts PostgreSQL for the Spring context test. Pushes to `main` additionally build the Docker image after tests pass.

## Production

Copy `.env.production.example` to `.env.production`, replace the placeholder secret, and deploy with:

```bash
docker compose --env-file .env.production up -d --build
```

Do not commit real environment files or production secrets.

## Project Structure

The application code is organized into `Controller`, `Api`, `Model`, `Service`, `Repository`, `Scheduled`, and `Configuration` packages.
