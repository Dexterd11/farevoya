CREATE TABLE airports (
    ident VARCHAR(10) PRIMARY KEY,
    type VARCHAR(32) NOT NULL,
    name TEXT NOT NULL,
    elevation_ft INTEGER,
    continent VARCHAR(2),
    iso_country VARCHAR(2),
    iso_region VARCHAR(16),
    municipality TEXT,
    icao_code VARCHAR(4),
    iata_code VARCHAR(3),
    gps_code VARCHAR(10),
    local_code VARCHAR(10),
    coordinates TEXT
);

CREATE INDEX airports_iata_code_idx ON airports (iata_code) WHERE iata_code IS NOT NULL;
CREATE INDEX airports_municipality_idx ON airports (municipality);
