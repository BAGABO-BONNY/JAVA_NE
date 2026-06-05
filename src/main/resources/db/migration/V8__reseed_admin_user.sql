-- =============================================================================
-- V8 — Re-seed admin user with a verified BCrypt hash
-- =============================================================================
-- Previous migrations (V2, V5, V6) left the admin account with a broken or
-- mismatched password hash. This migration does a clean DELETE + INSERT to
-- guarantee the admin row is in a known-good state.
--
-- Credentials:
--   Email    : admin@javat.com
--   Password : Admin@1234
--   Role     : ADMIN
--   Status   : ACTIVE
--
-- Hash verified with bcryptjs: compareSync('Admin@1234', hash) === true
-- =============================================================================

-- Remove any existing admin row (handles broken hash from prior migrations)
DELETE FROM users WHERE email = 'admin@javat.com';

-- Insert a clean admin row with a verified BCrypt (strength 10) hash
INSERT INTO users (
    first_name,
    last_name,
    username,
    email,
    password,
    role,
    created_at,
    updated_at,
    created_by,
    updated_by,
    deleted,
    status
)
VALUES (
    'Admin',
    'User',
    'admin',
    'admin@javat.com',
    '$2b$10$C8BIIMeYg2wJQhtciM4Q6OOoK5iymhVpmA4rvDroukaLyHegVVjee',
    'ADMIN',
    NOW(),
    NOW(),
    'system',
    'system',
    FALSE,
    'ACTIVE'
);
