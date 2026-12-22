
package com.smartbank.service;

import com.smartbank.database.DBConnection;
import com.smartbank.model.BankTransaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionMonitoringService {

    // =====================================
    // 1. VIEW ALL TRANSACTIONS
    // =====================================

    public List<BankTransaction> getAllTransactions()
            throws SQLException {

        String sql = """
                SELECT *
                FROM transactions
                ORDER BY transaction_id DESC
                """;

        List<BankTransaction> transactions =
                new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();

             PreparedStatement ps =
                     connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                transactions.add(mapTransaction(rs));
            }
        }

        return transactions;
    }

    // =====================================
    // 2. VIEW TRANSACTIONS BY STATUS
    // =====================================

    public List<BankTransaction> getTransactionsByStatus(
            String status) throws SQLException {

        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid transaction status.");
        }

        String normalizedStatus =
                status.trim().toUpperCase(Locale.ROOT);

        if (!List.of(
                "SUCCESS",
                "FAILED",
                "PENDING"
        ).contains(normalizedStatus)) {

            throw new IllegalArgumentException(
                    "Invalid transaction status.");
        }

        String sql = """
                SELECT *
                FROM transactions
                WHERE status = ?
                ORDER BY transaction_id DESC
                """;

        List<BankTransaction> transactions =
                new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();

             PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setString(1, normalizedStatus);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        }

        return transactions;
    }

    // =====================================
    // 3. VIEW FAILED TRANSACTIONS
    // =====================================

    public List<BankTransaction> getFailedTransactions()
            throws SQLException {

        return getTransactionsByStatus("FAILED");
    }

    // =====================================
    // 4. VIEW TRANSACTIONS WITHIN DATE RANGE
    // =====================================

    public List<BankTransaction> getTransactionsBetween(
            LocalDateTime startDate,
            LocalDateTime endDate) throws SQLException {

        if (startDate == null
                || endDate == null
                || startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Invalid transaction date range.");
        }

        String sql = """
                SELECT *
                FROM transactions
                WHERE created_at >= ?
                AND created_at <= ?
                ORDER BY created_at DESC
                """;

        List<BankTransaction> transactions =
                new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();

             PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setTimestamp(
                    1, Timestamp.valueOf(startDate));

            ps.setTimestamp(
                    2, Timestamp.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        }

        return transactions;
    }

    // =====================================
    // 5. VIEW TRANSACTION AUDIT HISTORY
    // =====================================

    public List<AuditEntry> getTransactionAudit(
            long transactionId) throws SQLException {

        if (transactionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid transaction ID.");
        }

        String sql = """
                SELECT
                    audit_id,
                    transaction_id,
                    event_type,
                    message,
                    created_at
                FROM transaction_audit
                WHERE transaction_id = ?
                ORDER BY audit_id DESC
                """;

        List<AuditEntry> auditEntries =
                new ArrayList<>();

        try (Connection connection =
                     DBConnection.getConnection();

             PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setLong(1, transactionId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp =
                            rs.getTimestamp("created_at");

                    auditEntries.add(new AuditEntry(
                            rs.getLong("audit_id"),
                            rs.getLong("transaction_id"),
                            rs.getString("event_type"),
                            rs.getString("message"),
                            timestamp == null
                                    ? null
                                    : timestamp.toLocalDateTime()
                    ));
                }
            }
        }

        return auditEntries;
    }

    // =====================================
    // 6. GENERATE TRANSACTION SUMMARY
    // =====================================

    public TransactionSummary getTransactionSummary()
            throws SQLException {

        String sql = """
                SELECT
                    COUNT(*) AS total_transactions,

                    SUM(
                        CASE
                            WHEN status = 'SUCCESS'
                            THEN 1 ELSE 0
                        END
                    ) AS successful,

                    SUM(
                        CASE
                            WHEN status = 'FAILED'
                            THEN 1 ELSE 0
                        END
                    ) AS failed,

                    SUM(
                        CASE
                            WHEN status = 'PENDING'
                            THEN 1 ELSE 0
                        END
                    ) AS pending,

                    COALESCE(
                        SUM(
                            CASE
                                WHEN status = 'SUCCESS'
                                THEN amount ELSE 0
                            END
                        ),
                        0
                    ) AS successful_amount

                FROM transactions
                """;

        try (Connection connection =
                     DBConnection.getConnection();

             PreparedStatement ps =
                     connection.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return new TransactionSummary(
                        rs.getLong("total_transactions"),
                        rs.getLong("successful"),
                        rs.getLong("failed"),
                        rs.getLong("pending"),
                        rs.getBigDecimal("successful_amount")
                );
            }
        }

        return new TransactionSummary(
                0,
                0,
                0,
                0,
                BigDecimal.ZERO
        );
    }

    // =====================================
    // HELPER: MAP DATABASE RECORD
    // =====================================

    private BankTransaction mapTransaction(
            ResultSet rs) throws SQLException {

        BankTransaction transaction =
                new BankTransaction();

        transaction.setTransactionId(
                rs.getLong("transaction_id"));

        transaction.setTransactionReference(
                rs.getString("transaction_reference"));

        transaction.setTransactionType(
                rs.getString("transaction_type"));

        int senderId =
                rs.getInt("sender_account_id");

        transaction.setSenderAccountId(
                rs.wasNull() ? null : senderId);

        int receiverId =
                rs.getInt("receiver_account_id");

        transaction.setReceiverAccountId(
                rs.wasNull() ? null : receiverId);

        transaction.setAmount(
                rs.getBigDecimal("amount"));

        transaction.setStatus(
                rs.getString("status"));

        transaction.setDescription(
                rs.getString("description"));

        Timestamp timestamp =
                rs.getTimestamp("created_at");

        if (timestamp != null) {
            transaction.setCreatedAt(
                    timestamp.toLocalDateTime());
        }

        return transaction;
    }

    // =====================================
    // AUDIT RECORD
    // =====================================

    public record AuditEntry(
            long auditId,
            long transactionId,
            String eventType,
            String message,
            LocalDateTime createdAt
    ) {
    }

    // =====================================
    // TRANSACTION SUMMARY
    // =====================================

    public record TransactionSummary(
            long totalTransactions,
            long successfulTransactions,
            long failedTransactions,
            long pendingTransactions,
            BigDecimal successfulAmount
    ) {
    }
}
