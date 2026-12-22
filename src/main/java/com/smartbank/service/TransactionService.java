
package com.smartbank.service;

import com.smartbank.dao.AccountDAO;
import com.smartbank.dao.TransactionDAO;
import com.smartbank.database.DBConnection;
import com.smartbank.model.Account;
import com.smartbank.model.BankTransaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class TransactionService {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // ==============================
    // DEPOSIT
    // ==============================

    public BankTransaction deposit(
            int receiverAccountId,
            BigDecimal amount,
            String description) throws SQLException {

        validateAccountId(receiverAccountId);
        validateAmount(amount);

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                Account receiver = lockAccount(
                        connection, receiverAccountId);

                validateActiveAccount(receiver);

                BigDecimal newBalance =
                        receiver.getBalance().add(amount);

                if (!accountDAO.updateBalance(
                        connection, receiverAccountId, newBalance)) {
                    throw new SQLException("Deposit balance update failed.");
                }

                BankTransaction transaction = new BankTransaction();

                transaction.setTransactionReference(generateReference());
                transaction.setTransactionType("DEPOSIT");
                transaction.setSenderAccountId(null);
                transaction.setReceiverAccountId(receiverAccountId);
                transaction.setAmount(amount);
                transaction.setStatus("SUCCESS");
                transaction.setDescription(description);

                saveTransaction(connection, transaction);

                saveAudit(connection, transaction,
                        "DEPOSIT", "Deposit completed successfully.");

                connection.commit();

                return transaction;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                try { TransactionFailureLogger.record("DEPOSIT", null, receiverAccountId, amount, e); } catch (SQLException logFailure) { e.addSuppressed(logFailure); }
                throw e;
            }
        }
    }

    // ==============================
    // WITHDRAWAL
    // ==============================

    public BankTransaction withdraw(
            int senderAccountId,
            BigDecimal amount,
            String description) throws SQLException {

        validateAccountId(senderAccountId);
        validateAmount(amount);

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                Account sender = lockAccount(
                        connection, senderAccountId);

                validateActiveAccount(sender);

                if (sender.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient account balance.");
                }

                BigDecimal newBalance =
                        sender.getBalance().subtract(amount);

                if (!accountDAO.updateBalance(
                        connection, senderAccountId, newBalance)) {
                    throw new SQLException(
                            "Withdrawal balance update failed.");
                }

                BankTransaction transaction = new BankTransaction();

                transaction.setTransactionReference(generateReference());
                transaction.setTransactionType("WITHDRAWAL");
                transaction.setSenderAccountId(senderAccountId);
                transaction.setReceiverAccountId(null);
                transaction.setAmount(amount);
                transaction.setStatus("SUCCESS");
                transaction.setDescription(description);

                saveTransaction(connection, transaction);

                saveAudit(connection, transaction,
                        "WITHDRAWAL",
                        "Withdrawal completed successfully.");

                connection.commit();

                return transaction;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                try { TransactionFailureLogger.record("WITHDRAWAL", senderAccountId, null, amount, e); } catch (SQLException logFailure) { e.addSuppressed(logFailure); }
                throw e;
            }
        }
    }

    // ==============================
    // FUND TRANSFER
    // ==============================

    public BankTransaction transfer(
            int senderAccountId,
            int receiverAccountId,
            BigDecimal amount,
            String description) throws SQLException {

        validateAccountId(senderAccountId);
        validateAccountId(receiverAccountId);
        validateAmount(amount);

        if (senderAccountId == receiverAccountId) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account.");
        }

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // Lock accounts in ascending ID order
                // to reduce deadlock risk.

                int firstId = Math.min(
                        senderAccountId, receiverAccountId);

                int secondId = Math.max(
                        senderAccountId, receiverAccountId);

                Account first = lockAccount(connection, firstId);
                Account second = lockAccount(connection, secondId);

                Account sender = senderAccountId == firstId
                        ? first : second;

                Account receiver = receiverAccountId == firstId
                        ? first : second;

                validateActiveAccount(sender);
                validateActiveAccount(receiver);

                if (sender.getBalance().compareTo(amount) < 0) {
                    throw new IllegalArgumentException(
                            "Insufficient account balance.");
                }

                BigDecimal senderBalance =
                        sender.getBalance().subtract(amount);

                BigDecimal receiverBalance =
                        receiver.getBalance().add(amount);

                if (!accountDAO.updateBalance(
                        connection, senderAccountId, senderBalance)) {
                    throw new SQLException(
                            "Sender balance update failed.");
                }

                if (!accountDAO.updateBalance(
                        connection, receiverAccountId, receiverBalance)) {
                    throw new SQLException(
                            "Receiver balance update failed.");
                }

                BankTransaction transaction = new BankTransaction();

                transaction.setTransactionReference(generateReference());
                transaction.setTransactionType("TRANSFER");
                transaction.setSenderAccountId(senderAccountId);
                transaction.setReceiverAccountId(receiverAccountId);
                transaction.setAmount(amount);
                transaction.setStatus("SUCCESS");
                transaction.setDescription(description);

                saveTransaction(connection, transaction);

                saveAudit(connection, transaction,
                        "TRANSFER",
                        "Fund transfer completed successfully.");

                connection.commit();

                return transaction;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                try { TransactionFailureLogger.record("TRANSFER", senderAccountId, receiverAccountId, amount, e); } catch (SQLException logFailure) { e.addSuppressed(logFailure); }
                throw e;
            }
        }
    }

    // ==============================
    // ACCOUNT LOCKING
    // ==============================

    private Account lockAccount(
            Connection connection,
            int accountId) throws SQLException {

        String sql = """
                SELECT *
                FROM accounts
                WHERE account_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Account account = new Account();

                    account.setAccountId(
                            rs.getInt("account_id"));

                    account.setCustomerId(
                            rs.getInt("customer_id"));

                    account.setAccountNumber(
                            rs.getString("account_number"));

                    account.setAccountType(
                            rs.getString("account_type"));

                    account.setBalance(
                            rs.getBigDecimal("balance"));

                    account.setStatus(
                            rs.getString("status"));

                    return account;
                }
            }
        }

        throw new IllegalArgumentException(
                "Account not found: " + accountId);
    }

    // ==============================
    // VALIDATION
    // ==============================

    private void validateAccountId(int accountId) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be a positive number.");
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transaction amount must be greater than zero.");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places.");
        }
        if (amount.compareTo(new BigDecimal("9999999999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "Amount exceeds the maximum supported by the database.");
        }
    }

    private void validateActiveAccount(Account account) {

        if (account == null ||
                !"ACTIVE".equals(account.getStatus())) {

            throw new IllegalArgumentException(
                    "Account is not active.");
        }
    }

    // ==============================
    // SAVE TRANSACTION
    // ==============================

    private void saveTransaction(
            Connection connection,
            BankTransaction transaction) throws SQLException {

        if (!transactionDAO.createTransaction(
                connection, transaction)) {

            throw new SQLException(
                    "Could not save transaction.");
        }
    }

    // ==============================
    // AUDIT RECORD
    // ==============================

    private void saveAudit(
            Connection connection,
            BankTransaction transaction,
            String eventType,
            String message) throws SQLException {

        String sql = """
                INSERT INTO transaction_audit
                (transaction_id, event_type, message)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setLong(1, transaction.getTransactionId());
            ps.setString(2, eventType);
            ps.setString(3, message);

            if (ps.executeUpdate() != 1) {
                throw new SQLException(
                        "Could not save transaction audit.");
            }
        }
    }

    // ==============================
    // REFERENCE GENERATOR
    // ==============================

    private String generateReference() {

        return "TXN-" +
                UUID.randomUUID().toString().toUpperCase();
    }
}
