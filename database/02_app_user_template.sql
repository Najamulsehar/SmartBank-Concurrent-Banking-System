-- Create a dedicated least-privilege MySQL user for SmartBank.
-- Replace CHANGE_ME_WITH_A_STRONG_UNIQUE_PASSWORD before executing.
-- Do not commit your real database password to source control.
CREATE USER IF NOT EXISTS 'smartbank_app'@'localhost'
    IDENTIFIED BY 'CHANGE_ME_WITH_A_STRONG_UNIQUE_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON smartbank_db.*
    TO 'smartbank_app'@'localhost';
FLUSH PRIVILEGES;
