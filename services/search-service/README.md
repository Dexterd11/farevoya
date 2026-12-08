# search-service

Owns flight search, provider aggregation, filtering, ranking, and caching.

The initial Spring Boot implementation currently lives at the repository root so the existing API remains runnable. Future extraction should move the root Kotlin source and Gradle application into this directory without changing the public service contract.

Primary endpoint currently available: `GET /api/v1/health`.
