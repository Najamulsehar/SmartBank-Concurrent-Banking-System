-- Optional demo administrator account.
-- 1. Run com.smartbank.GenerateAdminHash from a terminal and enter a strong
--    one-time admin password when prompted.
-- 2. Replace the placeholder below with the generated PBKDF2-SHA256 hash.
-- 3. Execute this script. Change the password after first login if appropriate.
-- Never commit a real password or a reusable production credential.

USE smartbank_db;

INSERT INTO users(username, email, password_hash, role, status)
SELECT
    'admin',
    'admin@smartbank.local',
    'REPLACE_WITH_GENERATED_PBKDF2_HASH',
    'ADMIN',
    'ACTIVE'
WHERE NOT EXISTS (
    SELECT 1 FROM users
    WHERE username = 'admin' OR email = 'admin@smartbank.local'
);
