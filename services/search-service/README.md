# search-service

Owns flight search, provider aggregation, filtering, ranking, and caching.

The service follows hexagonal architecture under `com.farevoya.search`: domain, application ports/use cases, inbound REST adapters, outbound supplier adapters, and configuration.

Primary endpoint currently available: `GET /api/v1/health`.
