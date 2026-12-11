# smm-adapter

Owns X, Threads, and Instagram publishing plus platform API integrations. It consumes approved deal content and reports publishing status.

## Publish trigger

```text
POST /api/v1/publish
```

When routed through Nginx, use `/api/smm/v1/publish`.

```json
{
  "idempotencyKey": "deal-2027-001",
  "platforms": ["X", "THREADS", "INSTAGRAM"],
  "text": "New flight deal from SFO to MNL.",
  "mediaUrl": "https://example.com/deal-image.jpg"
}
```

X and Threads support text posts. Instagram requires `mediaUrl` because its publishing API creates an image container before publishing. The same idempotency key returns the stored publication result instead of publishing again.

Provider configuration uses `SMM_X_*`, `SMM_THREADS_*`, and `SMM_INSTAGRAM_*` environment variables. Providers are disabled by default; enable only the platform credentials configured for the deployment.
