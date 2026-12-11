# Backend Services

Every directory here is an independently buildable, testable, containerized Kotlin/Spring Boot application. Each service follows hexagonal boundaries: `domain`, `application`, `adapter`, and `config`.

| Service | Responsibility | Storage |
| --- | --- | --- |
| `search-service` | Flight aggregation and supplier integrations | PostgreSQL, Redis |
| `chat-adapter` | Telegram, WhatsApp, and other messengers | PostgreSQL if needed |
| `ai-service` | Structured natural-language flight interpretation | None |
| `affiliate-service` | Provider-specific booking affiliate links | None |
| `smm-adapter` | Instagram, Threads, and X publishing | PostgreSQL |
| `notification-service` | Notification routing and delivery tracking | PostgreSQL |

The customer-facing application is in `frontend/web-app`. Booking is intentionally outside this initial platform boundary.

## Independent Lifecycle

```bash
make service-build SERVICE=search-service
make service-test SERVICE=search-service
make service-docker SERVICE=search-service
```

Each service owns its Gradle build, `application.yml`, tests, Dockerfile, and image lifecycle. Services that persist data add their Flyway migrations when persistence is implemented.
