-- V15 — Payments
CREATE TABLE IF NOT EXISTS payments (
    id                  BIGSERIAL       NOT NULL,
    bill_id             BIGINT          NOT NULL REFERENCES bills(id),
    amount              NUMERIC(12, 2)  NOT NULL,
    payment_method      VARCHAR(30)     NOT NULL,
    payment_date        DATE            NOT NULL,
    reference_number    VARCHAR(100),
    recorded_by         BIGINT          REFERENCES users(id),
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted             BOOLEAN         NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMPTZ,
    deleted_by          VARCHAR(100),
    status              VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_payments PRIMARY KEY (id),
    CONSTRAINT chk_payments_method CHECK (payment_method IN ('CASH', 'MOBILE_MONEY', 'BANK_TRANSFER', 'CARD')),
    CONSTRAINT chk_payments_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING'))
);

CREATE INDEX IF NOT EXISTS idx_payments_bill_id ON payments(bill_id);
