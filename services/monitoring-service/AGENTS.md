# Monitoring Service Instructions

## Responsibility

Own saved searches, schedules, price checks, alert conditions, and scheduled execution.

Keep scheduling and retry policies in application services. Supplier calls belong to `search-service` through a service contract.

## Data

Use the service-owned `monitoring_db` PostgreSQL database. Make scheduled jobs idempotent and safe to retry.

## Verification

```bash
./gradlew clean build
```

Test schedule calculations, duplicate prevention, failures, and retry limits without relying on wall-clock timing.
