# User Service Instructions

## Responsibility

Own accounts, preferences, and linked communication channels.

Minimize personal data, avoid logging identifiers, and keep authentication/provider details behind ports. Other services reference users by stable IDs only.

## Data

Use the service-owned `user_db` PostgreSQL database. No other service may access these tables directly.

## Verification

```bash
./gradlew clean build
```

Cover validation, authorization boundaries, privacy behavior, and linked-channel lifecycle with isolated tests.
