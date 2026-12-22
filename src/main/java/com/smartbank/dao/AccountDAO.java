
package com.smartbank.dao;

import com.smartbank.model.Account;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public boolean createAccount(Connection connection, Account account)
            throws SQLException {

        String sql = """
                INSERT INTO accounts
                (customer_id, account_number, account_type, balance, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountNumber());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getBalance());
            ps.setString(5, account.getStatus());

            int affectedRows = ps.executeUpdate();
            if (affectedRows != 1) {
                return false;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Account insert succeeded but no generated account ID was returned.");
                }
                account.setAccountId(keys.getInt(1));
            }
            return true;
        }
    }

    public Account findById(Connection connection, int accountId)
            throws SQLException {

        String sql = "SELECT * FROM accounts WHERE account_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapAccount(rs);
                }
            }
        }

        return null;
    }

    public Account findByAccountNumber(Connection connection,
                                       String accountNumber)
            throws SQLException {

        String sql = """
                SELECT * FROM accounts
                WHERE account_number = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapAccount(rs);
                }
            }
        }

        return null;
    }

    public List<Account> findByCustomerId(Connection connection,
                                          int customerId)
            throws SQLException {

        String sql = """
                SELECT * FROM accounts
                WHERE customer_id = ?
                ORDER BY account_id
                """;

        List<Account> accounts = new ArrayList<>();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    accounts.add(mapAccount(rs));
                }
            }
        }

        return accounts;
    }

    public boolean updateBalance(Connection connection,
                                 int accountId, BigDecimal balance)
            throws SQLException {

        String sql = """
                UPDATE accounts
                SET balance = ?
                WHERE account_id = ?
                AND status = 'ACTIVE'
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, balance);
            ps.setInt(2, accountId);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateStatus(Connection connection,
                                int accountId, String status)
            throws SQLException {

        String sql = """
                UPDATE accounts
                SET status = ?
                WHERE account_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, accountId);

            return ps.executeUpdate() == 1;
        }
    }

    private Account mapAccount(ResultSet rs) throws SQLException {

        Timestamp timestamp = rs.getTimestamp("created_at");

        Account account = new Account();

        account.setAccountId(rs.getInt("account_id"));
        account.setCustomerId(rs.getInt("customer_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setStatus(rs.getString("status"));

        if (timestamp != null) {
            account.setCreatedAt(timestamp.toLocalDateTime());
        }

        return account;
    }
}
