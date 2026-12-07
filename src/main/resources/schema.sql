CREATE TABLE IF NOT EXISTS towers (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    code         VARCHAR(8)               NOT NULL UNIQUE,
    name         VARCHAR(64)
);

CREATE TABLE IF NOT EXISTS doors (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    tower_id          BIGINT                   DEFAULT 1 REFERENCES towers (id),
    no                VARCHAR(8)               NOT NULL,
    size_class        VARCHAR(1)               NOT NULL,
    current_parcel_id BIGINT
);

-- A parcel in a door. Its public id (P001) is made from `id`; the database id itself is never shown.
-- The pickup code is stored only as a keyed hash, with the moment it expires.
CREATE TABLE IF NOT EXISTS parcels (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    tower_id        BIGINT                   NOT NULL REFERENCES towers (id),
    flat            VARCHAR(8)               NOT NULL,
    size_class      VARCHAR(1)               NOT NULL,
    door_id         BIGINT                   NOT NULL REFERENCES doors (id),
    dropped_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    collected_at    TIMESTAMP WITH TIME ZONE,
    state           VARCHAR(10)              NOT NULL,
    code_hash       VARCHAR(64)              NOT NULL,
    code_expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    code_used_at    TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS residents (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    tower_id     BIGINT                   DEFAULT 1 REFERENCES towers (id),
    flat         VARCHAR(8)               NOT NULL,
    name         VARCHAR(100)
);