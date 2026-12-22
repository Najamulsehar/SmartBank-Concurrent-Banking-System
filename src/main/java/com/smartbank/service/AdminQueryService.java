package com.smartbank.service;

import com.smartbank.database.DBConnection;
import java.sql.*;
import java.util.*;

/** Read-only administrative queries; callers must already have an ADMIN session. */
public class AdminQueryService {
    public record CustomerAccountRow(int customerId, String fullName, String username,
            String email, String phone, int accountId, String accountNumber,
            String accountType, java.math.BigDecimal balance, String accountStatus) {}

    public List<CustomerAccountRow> getCustomerAccounts() throws SQLException {
        String sql = """
            SELECT c.customer_id,c.full_name,u.username,u.email,c.phone,
                   a.account_id,a.account_number,a.account_type,a.balance,a.status
            FROM customers c JOIN users u ON u.user_id=c.user_id
            LEFT JOIN accounts a ON a.customer_id=c.customer_id
            ORDER BY c.customer_id,a.account_id
            """;
        List<CustomerAccountRow> rows=new ArrayList<>();
        try(Connection con=DBConnection.getConnection(); PreparedStatement ps=con.prepareStatement(sql); ResultSet rs=ps.executeQuery()) {
            while(rs.next()) { int id=rs.getInt("account_id"); Integer accountId=rs.wasNull()?null:id;
                rows.add(new CustomerAccountRow(rs.getInt("customer_id"),rs.getString("full_name"),rs.getString("username"),rs.getString("email"),rs.getString("phone"),accountId==null?0:accountId,rs.getString("account_number"),rs.getString("account_type"),rs.getBigDecimal("balance"),rs.getString("status"))); }
        }
        return rows;
    }

    public List<FailureAttempt> getFailedAttempts() throws SQLException {
        String sql="SELECT failure_id,transaction_type,sender_account_id,receiver_account_id,amount,reason,attempted_at FROM transaction_failures ORDER BY failure_id DESC";
        List<FailureAttempt> rows=new ArrayList<>();
        try(Connection con=DBConnection.getConnection();PreparedStatement ps=con.prepareStatement(sql);ResultSet rs=ps.executeQuery()) {
            while(rs.next()) rows.add(new FailureAttempt(rs.getLong(1),rs.getString(2),(Integer)rs.getObject(3),(Integer)rs.getObject(4),rs.getBigDecimal(5),rs.getString(6),rs.getTimestamp(7).toLocalDateTime()));
        }
        return rows;
    }
    public record FailureAttempt(long id,String type,Integer sender,Integer receiver,java.math.BigDecimal amount,String reason,java.time.LocalDateTime attemptedAt) {}
}
