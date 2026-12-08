# Farevoya

Starter Kotlin Spring Boot API with PostgreSQL, Nginx, Docker Compose, and a Postman collection.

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

Import `postman/Farevoya.postman_collection.json` into Postman to try the sample endpoints.

## Production

Copy `.env.production.example` to `.env.production`, replace the placeholder secret, and deploy with:

```bash
docker compose --env-file .env.production up -d --build
```

Do not commit real environment files or production secrets.

## Project Structure

The application code is organized into `Controller`, `Api`, `Model`, `Service`, `Repository`, `Scheduled`, and `Configuration` packages.
