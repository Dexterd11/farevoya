# Conversation Service Instructions

## Responsibility

Own AI orchestration, intent recognition, conversation context, and search interpretation.

Keep model-provider clients behind outbound ports and keep prompts, provider DTOs, and credentials out of the domain layer.

## Data

Use `conversation_db` for durable context and Redis for short-lived context/cache state. User and search data must be accessed through service contracts.

## Verification

```bash
./gradlew clean build
```

Use deterministic AI fakes or HTTP stubs. Automated tests must not call external AI providers.
