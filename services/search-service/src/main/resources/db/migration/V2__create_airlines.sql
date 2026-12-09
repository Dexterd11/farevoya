CREATE TABLE airlines (
    iata_code VARCHAR(3) PRIMARY KEY,
    icao_code VARCHAR(4),
    name TEXT NOT NULL,
    alias TEXT
);

CREATE INDEX airlines_name_idx ON airlines (LOWER(name));
CREATE INDEX airlines_alias_idx ON airlines (LOWER(alias)) WHERE alias IS NOT NULL;
CREATE INDEX airlines_icao_code_idx ON airlines (icao_code) WHERE icao_code IS NOT NULL;
