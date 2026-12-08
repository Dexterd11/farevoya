# Chat Adapter Instructions

## Responsibility

Own Telegram, WhatsApp, Messenger, Discord, and future messaging-channel integrations.

Normalize provider webhooks into internal messages and forward conversation work to `conversation-service`. Keep provider SDK models inside outbound/inbound adapters.

## Data

Use `chat_db` only for channel metadata or delivery state that this service owns. Do not store conversation context here.

## Verification

```bash
./gradlew clean build
```

Use HTTP stubs and fixture payloads for channel tests. Never use real messaging credentials in tests.
