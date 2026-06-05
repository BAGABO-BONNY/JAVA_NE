-- V16 — In-app notifications
CREATE TABLE IF NOT EXISTS notifications (
    id                  BIGSERIAL       NOT NULL,
    customer_id         BIGINT          NOT NULL REFERENCES customers(id),
    user_id             BIGINT          REFERENCES users(id),
    message             TEXT            NOT NULL,
    notification_type   VARCHAR(30)     NOT NULL,
    read_flag           BOOLEAN         NOT NULL DEFAULT FALSE,
    related_bill_id     BIGINT          REFERENCES bills(id),
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    deleted             BOOLEAN         NOT NULL DEFAULT FALSE,
    deleted_at          TIMESTAMPTZ,
    deleted_by          VARCHAR(100),
    status              VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_notifications PRIMARY KEY (id),
    CONSTRAINT chk_notifications_type CHECK (notification_type IN ('BILL_GENERATED', 'PAYMENT_RECEIVED', 'BILL_OVERDUE')),
    CONSTRAINT chk_notifications_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'PENDING'))
);

CREATE INDEX IF NOT EXISTS idx_notifications_customer_id ON notifications(customer_id);
