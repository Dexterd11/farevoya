# Search Service Instructions

## Responsibility

Own flight aggregation, supplier integrations, filtering, ranking, and service-local caching.

## Structure

- Keep domain models and rules under `com.farevoya.search.domain`.
- Keep use cases and ports under `com.farevoya.search.application`.
- Keep REST, Kafka, supplier, persistence, and cache adapters under `com.farevoya.search.adapter`.
- Keep Spring wiring under `com.farevoya.search.config`.
- Keep supplier DTOs out of the domain model.

## Data

Use the service-owned `search_db` PostgreSQL database and Redis for cache data. Never access another service database.

## Verification

```bash
./gradlew clean build
```

Use deterministic supplier fakes in tests. Do not call paid supplier APIs from automated tests.
