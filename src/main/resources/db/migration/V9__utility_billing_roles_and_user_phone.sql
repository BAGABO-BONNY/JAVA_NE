-- V9 — Utility Billing roles + user phone number
ALTER TABLE users DROP CONSTRAINT IF EXISTS chk_users_role;
UPDATE users SET role = 'CUSTOMER'  WHERE role = 'USER';
UPDATE users SET role = 'OPERATOR'  WHERE role = 'MODERATOR';
ALTER TABLE users ADD CONSTRAINT chk_users_role
    CHECK (role IN ('ADMIN', 'OPERATOR', 'FINANCE', 'CUSTOMER'));

ALTER TABLE users ADD COLUMN IF NOT EXISTS phone_number VARCHAR(20);
