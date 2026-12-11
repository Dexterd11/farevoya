CREATE TABLE smm_publications (
    id BIGSERIAL PRIMARY KEY,
    idempotency_key VARCHAR(200) NOT NULL UNIQUE,
    request_json TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    publications_json TEXT NOT NULL
);
