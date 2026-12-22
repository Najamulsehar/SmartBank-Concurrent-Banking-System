package com.smartbank.service;

import com.smartbank.database.DBConnection;
import java.math.BigDecimal;
import java.sql.*;

/** Persists rejected attempts separately from financial transactions. */
public final class TransactionFailureLogger {
    private TransactionFailureLogger() {}
    public static void record(String type, Integer sender, Integer receiver, BigDecimal amount, Throwable failure) throws SQLException {
        String sql="INSERT INTO transaction_failures(transaction_type,sender_account_id,receiver_account_id,amount,reason) VALUES(?,?,?,?,?)";
        try(Connection con=DBConnection.getConnection();PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1,type); if(sender==null)ps.setNull(2,Types.INTEGER);else ps.setInt(2,sender);
            if(receiver==null)ps.setNull(3,Types.INTEGER);else ps.setInt(3,receiver);
            ps.setBigDecimal(4,amount); String reason=failure==null?"Rejected":failure.getMessage();
            if(reason==null||reason.isBlank())reason=failure.getClass().getSimpleName();
            ps.setString(5,reason.length()>500?reason.substring(0,500):reason); ps.executeUpdate();
        }
    }
}
