
package com.smartbank.service;

import com.smartbank.dao.TransactionDAO;
import com.smartbank.database.DBConnection;
import com.smartbank.model.BankTransaction;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TransactionQueryService {

    private final TransactionDAO transactionDAO =
            new TransactionDAO();

    // =====================================
    // GET TRANSACTION HISTORY BY ACCOUNT
    // =====================================

    public List<BankTransaction> getAccountTransactions(
            int accountId) throws SQLException {

        if (accountId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account ID.");
        }

        try (Connection connection =
                     DBConnection.getConnection()) {

            return transactionDAO.findByAccountId(
                    connection, accountId);
        }
    }

    // =====================================
    // SEARCH TRANSACTION BY REFERENCE
    // =====================================

    public BankTransaction getTransactionByReference(
            String reference) throws SQLException {

        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException(
                    "Transaction reference is required.");
        }

        try (Connection connection =
                     DBConnection.getConnection()) {

            return transactionDAO.findByReference(
                    connection, reference.trim());
        }
    }

    // =====================================
    // SEARCH TRANSACTION BY ID
    // =====================================

    public BankTransaction getTransactionById(
            long transactionId) throws SQLException {

        if (transactionId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid transaction ID.");
        }

        try (Connection connection =
                     DBConnection.getConnection()) {

            return transactionDAO.findById(
                    connection, transactionId);
        }
    }
}
