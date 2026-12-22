use smartbank_db;
USE smartbank_db;

ALTER TABLE transactions
ADD CONSTRAINT chk_transaction_accounts
CHECK (
    (
        transaction_type = 'DEPOSIT'
        AND sender_account_id IS NULL
        AND receiver_account_id IS NOT NULL
    )
    OR
    (
        transaction_type = 'WITHDRAWAL'
        AND sender_account_id IS NOT NULL
        AND receiver_account_id IS NULL
    )
    OR
    (
        transaction_type = 'TRANSFER'
        AND sender_account_id IS NOT NULL
        AND receiver_account_id IS NOT NULL
        AND sender_account_id <> receiver_account_id
    )
);
SHOW CREATE TABLE transactions;

SELECT
    CONSTRAINT_NAME,
    CHECK_CLAUSE
FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'smartbank_db'
AND CONSTRAINT_NAME = 'chk_transaction_accounts';

USE smartbank_db;

SHOW INDEX FROM accounts;
SHOW INDEX FROM transactions;
SHOW INDEX FROM transaction_audit;
SHOW INDEX FROM audit_logs;