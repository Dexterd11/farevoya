# search-service

Owns flight search, provider aggregation, filtering, ranking, and caching.

The service follows hexagonal architecture under `com.farevoya.search`: domain, application ports/use cases, inbound REST adapters, outbound supplier adapters, and configuration.

Primary endpoints currently available: `POST /api/v1/searches`, `GET /api/v1/airports`, and `GET /api/v1/airlines`.

`GET /api/v1/airlines?query=delta&limit=8` searches the IATA airline directory by IATA code, ICAO code, name, or alias.
