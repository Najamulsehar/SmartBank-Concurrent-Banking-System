
package com.smartbank.dao;

import com.smartbank.model.BankTransaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public boolean createTransaction(Connection connection,
                                     BankTransaction transaction)
            throws SQLException {

        String sql = """
                INSERT INTO transactions
                (transaction_reference, transaction_type,
                 sender_account_id, receiver_account_id,
                 amount, status, description)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, transaction.getTransactionReference());
            ps.setString(2, transaction.getTransactionType());

            if (transaction.getSenderAccountId() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, transaction.getSenderAccountId());
            }

            if (transaction.getReceiverAccountId() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, transaction.getReceiverAccountId());
            }

            ps.setBigDecimal(5, transaction.getAmount());
            ps.setString(6, transaction.getStatus());
            ps.setString(7, transaction.getDescription());

            int affectedRows = ps.executeUpdate();
            if (affectedRows != 1) {
                return false;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Transaction insert succeeded but no generated transaction ID was returned.");
                }
                transaction.setTransactionId(keys.getLong(1));
            }
            return true;
        }
    }

    public BankTransaction findById(Connection connection,
                                    long transactionId)
            throws SQLException {

        String sql = """
                SELECT * FROM transactions
                WHERE transaction_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, transactionId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapTransaction(rs);
                }
            }
        }

        return null;
    }

    public BankTransaction findByReference(Connection connection,
                                           String reference)
            throws SQLException {

        String sql = """
                SELECT * FROM transactions
                WHERE transaction_reference = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, reference);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapTransaction(rs);
                }
            }
        }

        return null;
    }

    public List<BankTransaction> findByAccountId(Connection connection,
                                                  int accountId)
            throws SQLException {

        String sql = """
                SELECT * FROM transactions
                WHERE sender_account_id = ?
                OR receiver_account_id = ?
                ORDER BY transaction_id DESC
                """;

        List<BankTransaction> transactions = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            ps.setInt(2, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    transactions.add(mapTransaction(rs));
                }
            }
        }

        return transactions;
    }

    public boolean updateStatus(Connection connection,
                                long transactionId, String status)
            throws SQLException {

        String sql = """
                UPDATE transactions
                SET status = ?
                WHERE transaction_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setLong(2, transactionId);

            return ps.executeUpdate() == 1;
        }
    }

    private BankTransaction mapTransaction(ResultSet rs)
            throws SQLException {

        Timestamp timestamp = rs.getTimestamp("created_at");

        BankTransaction transaction = new BankTransaction();

        transaction.setTransactionId(rs.getLong("transaction_id"));
        transaction.setTransactionReference(
                rs.getString("transaction_reference"));
        transaction.setTransactionType(
                rs.getString("transaction_type"));

        int senderId = rs.getInt("sender_account_id");
        transaction.setSenderAccountId(
                rs.wasNull() ? null : senderId);

        int receiverId = rs.getInt("receiver_account_id");
        transaction.setReceiverAccountId(
                rs.wasNull() ? null : receiverId);

        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setStatus(rs.getString("status"));
        transaction.setDescription(rs.getString("description"));

        if (timestamp != null) {
            transaction.setCreatedAt(timestamp.toLocalDateTime());
        }

        return transaction;
    }
}
