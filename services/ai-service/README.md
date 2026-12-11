# AI Service

Interprets natural-language flight requests into a structured `SearchDraft`. It does not search flights or validate supplier availability.

## Endpoint

`POST /api/v1/interpret`

The OpenAI API is configured with `OPENAI_API_KEY`, `OPENAI_BASE_URL`, and `OPENAI_MODEL`. The default model is `gpt-4o-mini`.
