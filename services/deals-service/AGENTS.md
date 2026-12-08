# Deals Service Instructions

## Responsibility

Own automated discovery, scoring, verification, and approval of flight deals for public distribution.

Consume normalized results from `search-service`; do not implement supplier integrations here. Never invent fare, availability, baggage, or booking data.

## Data

Use the service-owned `deals_db` PostgreSQL database for deal state and publication decisions.

## Verification

```bash
./gradlew clean build
```

Test scoring, duplicate detection, stale prices, verification failures, and publication eligibility using deterministic fixtures.
