-- V18 — Seed staff users, sample customer, meters, tariffs
-- Password for all seeded users: Admin@1234
-- Hash: $2a$12$LFzYDzFjW5/sobDavnnG5ON314MRp5dvkjOfbwVXGROl/Y.S4HMji

INSERT INTO users (first_name, last_name, username, email, phone_number, password, role,
                   created_at, updated_at, created_by, updated_by, deleted, status)
VALUES
    ('Operator', 'User', 'operator', 'operator@wasac.rw', '0788000001',
     '$2a$12$LFzYDzFjW5/sobDavnnG5ON314MRp5dvkjOfbwVXGROl/Y.S4HMji', 'OPERATOR',
     NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'),
    ('Finance', 'Officer', 'finance', 'finance@wasac.rw', '0788000002',
     '$2a$12$LFzYDzFjW5/sobDavnnG5ON314MRp5dvkjOfbwVXGROl/Y.S4HMji', 'FINANCE',
     NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'),
    ('Jean', 'Mukiza', 'jmukiza', 'customer@wasac.rw', '0788000003',
     '$2a$12$LFzYDzFjW5/sobDavnnG5ON314MRp5dvkjOfbwVXGROl/Y.S4HMji', 'CUSTOMER',
     NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE')
ON CONFLICT (email) DO NOTHING;

INSERT INTO customers (user_id, first_name, last_name, national_id, email, phone_number, address,
                       created_at, updated_at, created_by, updated_by, deleted, status)
SELECT u.id, 'Jean', 'Mukiza', '1199880012345678', 'customer@wasac.rw', '0788000003',
       'KG 15 Ave, Kigali', NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'
FROM users u WHERE u.email = 'customer@wasac.rw'
ON CONFLICT (national_id) DO NOTHING;

INSERT INTO meters (customer_id, meter_number, meter_type, installation_date, last_reading_value,
                    created_at, updated_at, created_by, updated_by, deleted, status)
SELECT c.id, 'WTR-001-KGL', 'WATER', '2024-01-15', 120.00,
       NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'
FROM customers c WHERE c.national_id = '1199880012345678'
ON CONFLICT (meter_number) DO NOTHING;

INSERT INTO meters (customer_id, meter_number, meter_type, installation_date, last_reading_value,
                    created_at, updated_at, created_by, updated_by, deleted, status)
SELECT c.id, 'ELC-001-KGL', 'ELECTRICITY', '2024-01-15', 450.00,
       NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'
FROM customers c WHERE c.national_id = '1199880012345678'
ON CONFLICT (meter_number) DO NOTHING;

INSERT INTO tariffs (name, utility_type, tariff_type, version, rate_per_unit,
                     tier1_limit, tier1_rate, tier2_rate, fixed_charge, vat_rate, penalty_rate,
                     effective_from, effective_to,
                     created_at, updated_at, created_by, updated_by, deleted, status)
VALUES
    ('Water Flat v1', 'WATER', 'FLAT', 1, 350.00, NULL, NULL, NULL, 500.00, 18.00, 5.00,
     '2025-01-01', NULL, NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE'),
    ('Electricity Tiered v1', 'ELECTRICITY', 'TIERED', 1, NULL, 100.00, 120.00, 180.00, 1000.00, 18.00, 5.00,
     '2025-01-01', NULL, NOW(), NOW(), 'system', 'system', FALSE, 'ACTIVE')
ON CONFLICT (utility_type, version) DO NOTHING;
