-- V20 — Track email delivery for billing notifications
ALTER TABLE notifications
    ADD COLUMN IF NOT EXISTS email_sent BOOLEAN NOT NULL DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_notifications_email_sent ON notifications(email_sent)
    WHERE email_sent = FALSE;
