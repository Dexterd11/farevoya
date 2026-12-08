# Farevoya Services

Farevoya is organized as independently deployable services. Each service owns its domain, persistence, APIs, and integrations. Services should communicate through versioned HTTP APIs and asynchronous events rather than sharing database tables.

## Service Map

| Service | Responsibility | Current status |
| --- | --- | --- |
| `search-service` | Flight search, aggregation, filtering, ranking, caching | Initial Spring Boot implementation at the repository root |
| `web-frontend` | Customer-facing website | Skeleton |
| `chat-adapter` | Telegram, WhatsApp, Messenger, Discord | Skeleton |
| `conversation-service` | AI, intent recognition, conversation context | Skeleton |
| `smm-adapter` | X, Threads, Instagram publishing and API integration | Skeleton |
| `user-service` | Accounts, preferences, linked channels | Skeleton |
| `monitoring-service` | Saved searches, scheduled price checks, price alerts | Skeleton |
| `deals-service` | Discovering interesting flight deals for public distribution | Skeleton |
| `notification-service` | Notification routing, delivery tracking, and retries | Skeleton |
| `booking-service` | Future reservations, payments, and ticketing | Skeleton |

Each directory contains the service contract and its initial implementation notes. The root application is currently the first extracted service, `search-service`.
