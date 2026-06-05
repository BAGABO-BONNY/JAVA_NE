-- V19 — Split phone into country code (+250 default) and local number
ALTER TABLE users ADD COLUMN IF NOT EXISTS country_code VARCHAR(5) NOT NULL DEFAULT '+250';
ALTER TABLE customers ADD COLUMN IF NOT EXISTS country_code VARCHAR(5) NOT NULL DEFAULT '+250';

-- Normalize existing Rwanda numbers stored with leading 0 (0788123456 → 788123456)
UPDATE users
SET    country_code = '+250',
       phone_number = SUBSTRING(phone_number FROM 2)
WHERE  phone_number LIKE '0%' AND LENGTH(phone_number) = 10;

UPDATE customers
SET    country_code = '+250',
       phone_number = SUBSTRING(phone_number FROM 2)
WHERE  phone_number LIKE '0%' AND LENGTH(phone_number) = 10;
