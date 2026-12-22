USE smartbank_db;

-- Rejected attempts are logged separately. They are NOT financial transactions,
-- and therefore cannot affect account balances or successful transaction totals.
CREATE TABLE IF NOT EXISTS transaction_failures (
    failure_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_type ENUM('DEPOSIT','WITHDRAWAL','TRANSFER') NOT NULL,
    sender_account_id INT NULL,
    receiver_account_id INT NULL,
    amount DECIMAL(15,2) NULL,
    reason VARCHAR(500) NOT NULL,
    attempted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_failure_attempted_at (attempted_at),
    INDEX idx_failure_type (transaction_type)
) ENGINE=InnoDB;
