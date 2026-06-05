-- V12 — Meter readings
CREATE TABLE IF NOT EXISTS meter_readings (
    id                  BIGSERIAL       NOT NULL,
    meter_id            BIGINT          NOT NULL REFERENCES meters(id),
    previous_reading    NUMERIC(12, 2)  NOT NULL,
    current_reading     NUMERIC(12, 2)  NOT NULL,
    reading_date        DATE            NOT NULL,
    reading_month       INT             NOT NULL,
    reading_year        INT             NOT NULL,
    recorded_by         BIGINT          REFERENCES users(id),
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted             BOOLEAN         NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMPTZ,
    deleted_by          VARCHAR(100),
    status              VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_meter_readings PRIMARY KEY (id),
    CONSTRAINT uq_meter_readings_meter_period UNIQUE (meter_id, reading_month, reading_year),
    CONSTRAINT chk_meter_readings_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING'))
);

CREATE INDEX IF NOT EXISTS idx_meter_readings_meter_id ON meter_readings(meter_id);
