
USE smartbank_db;

-- Customer outgoing transaction history
CREATE INDEX idx_transactions_sender_created
ON transactions(sender_account_id, created_at);

-- Customer incoming transaction history
CREATE INDEX idx_transactions_receiver_created
ON transactions(receiver_account_id, created_at);

-- Admin transaction monitoring
CREATE INDEX idx_transactions_status_created
ON transactions(status, created_at);

-- Transaction audit history
CREATE INDEX idx_transaction_audit_history
ON transaction_audit(transaction_id, created_at);

-- Admin activity history
CREATE INDEX idx_audit_logs_history
ON audit_logs(actor_user_id, created_at);

SHOW INDEX FROM transactions;
SHOW INDEX FROM transaction_audit;
SHOW INDEX FROM audit_logs;