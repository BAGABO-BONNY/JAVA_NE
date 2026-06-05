-- V11 — Meters
CREATE TABLE IF NOT EXISTS meters (
    id                  BIGSERIAL       NOT NULL,
    customer_id         BIGINT          NOT NULL REFERENCES customers(id),
    meter_number        VARCHAR(50)     NOT NULL,
    meter_type          VARCHAR(20)     NOT NULL,
    installation_date   DATE            NOT NULL,
    last_reading_value  NUMERIC(12, 2)  NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted             BOOLEAN         NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMPTZ,
    deleted_by          VARCHAR(100),
    status              VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_meters PRIMARY KEY (id),
    CONSTRAINT uq_meters_number UNIQUE (meter_number),
    CONSTRAINT chk_meters_type CHECK (meter_type IN ('WATER', 'ELECTRICITY')),
    CONSTRAINT chk_meters_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING'))
);

CREATE INDEX IF NOT EXISTS idx_meters_customer_id ON meters(customer_id);
