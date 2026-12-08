# Notification Service Instructions

## Responsibility

Own notification routing, provider delivery, delivery tracking, idempotency, and bounded retries.

Keep email, push, Telegram, WhatsApp, and future provider clients behind outbound ports. Do not let callers send directly to providers.

## Data

Use the service-owned `notification_db` PostgreSQL database for delivery records and retry state.

## Verification

```bash
./gradlew clean build
```

Test routing, idempotency keys, transient failures, retry backoff, permanent failures, and provider timeouts with stubs.
