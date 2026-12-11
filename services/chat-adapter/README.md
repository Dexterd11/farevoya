# chat-adapter

Owns inbound and outbound Telegram and WhatsApp integrations for flight search.

Telegram and WhatsApp webhook adapters for flight search.

## Webhook

The webhook endpoint is:

```text
POST /api/v1/webhooks/telegram
```

When routed through the development Nginx proxy, use `/api/chat/v1/webhooks/telegram`.

Register the webhook with Telegram after the service is publicly reachable:

```bash
curl -X POST "https://api.telegram.org/bot${TELEGRAM_BOT_TOKEN}/setWebhook" \
  --data-urlencode "url=https://YOUR_PUBLIC_HOST/api/chat/v1/webhooks/telegram"
```

## Search Commands

```text
/search SFO JFK 2027-01-07
/search SFO JFK 2027-01-07 2027-01-14
```

Natural-language messages are extracted into facts by `ai-service`. The adapter stores incomplete sessions in Redis with a short TTL, validates airport existence through `search-service`, then formats deterministic results and sends the response through the configured channel client.

Required configuration:

- `TELEGRAM_BOT_TOKEN`
- `SEARCH_SERVICE_BASE_URL`
- `REDIS_HOST`
- `REDIS_PORT`

## WhatsApp Cloud API

The WhatsApp webhook endpoints are:

```text
GET  /api/v1/webhooks/whatsapp
POST /api/v1/webhooks/whatsapp
```

Through Nginx, configure the Meta webhook URL as:

```text
https://YOUR_PUBLIC_HOST/api/chat/v1/webhooks/whatsapp
```

Set the Meta webhook verify token to `WHATSAPP_VERIFY_TOKEN`. Configure the WhatsApp Cloud API credentials with `WHATSAPP_ACCESS_TOKEN` and `WHATSAPP_PHONE_NUMBER_ID`.

The WhatsApp adapter accepts the same `/search SFO JFK 2027-01-07` and return-trip commands as Telegram, calls `search-service`, and sends the formatted result through the WhatsApp Cloud API.
