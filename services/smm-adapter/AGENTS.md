# SMM Adapter Instructions

## Responsibility

Own publishing and API integrations for Instagram, Threads, and X.

Keep platform-specific payloads and authentication inside adapters. Publishing must be idempotent and expose delivery status to callers.

## Data

Use the service-owned `smm_db` PostgreSQL database for publication records and provider IDs. Never publish directly from `deals-service`.

## Verification

```bash
./gradlew clean build
```

Use provider API stubs and never send real social-media posts from automated tests.
