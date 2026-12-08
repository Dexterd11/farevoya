# Architecture

Farevoya is a hexagonal microservice platform. Services own their data, expose REST APIs, and exchange asynchronous events through Kafka. Redis is used only for service-local caching and context state.
