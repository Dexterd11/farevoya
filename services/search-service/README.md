# search-service

Owns flight search, provider aggregation, filtering, ranking, and caching.

The service follows hexagonal architecture under `com.farevoya.search`: domain, application ports/use cases, inbound REST adapters, outbound supplier adapters, and configuration.

Primary endpoints currently available: `POST /api/v1/searches`, `GET /api/v1/airports`, and `GET /api/v1/airlines`.

`GET /api/v1/airlines?query=delta&limit=8` searches the IATA airline directory by IATA code, ICAO code, name, or alias.

Flight searches support `maxStops`, `page`, and `pageSize` filters. Results are validated, deduplicated by itinerary and fare conditions, ranked by price, duration, and stops, and returned with `totalOffers`, `totalPages`, and source, airline, and stop-count aggregations.

Each offer includes an explicit `provider` value identifying the supplier that returned the fare.
Search results are cached in Redis for five minutes by default. Cache reads and writes fail open if Redis is unavailable. A cached response is marked with `cached: true`, and cached fares carry the same marker. Ignav requests use a two-second connect timeout, an eight-second per-attempt read timeout, a ten-second total deadline, up to three attempts for transport, 429, and 5xx failures, `Retry-After` support for 429 responses, exponential backoff, and a five-request-per-second process-local rate limit. These values can be overridden with `SEARCH_CACHE_TTL`, `IGNAV_CONNECT_TIMEOUT`, `IGNAV_READ_TIMEOUT`, `IGNAV_TOTAL_TIMEOUT`, `IGNAV_MAX_ATTEMPTS`, `IGNAV_RETRY_BACKOFF`, and `IGNAV_REQUESTS_PER_SECOND`.
