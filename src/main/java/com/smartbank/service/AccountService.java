
package com.smartbank.service;

import com.smartbank.dao.AccountDAO;
import com.smartbank.database.DBConnection;
import com.smartbank.model.Account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class AccountService {

    private final AccountDAO accountDAO;

    public AccountService() {
        this.accountDAO = new AccountDAO();
    }

    // Retrieve account using account ID
    public Account getAccountById(int accountId)
            throws SQLException {

        if (accountId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account ID."
            );
        }

        try (Connection connection = DBConnection.getConnection()) {

            return accountDAO.findById(connection, accountId);
        }
    }

    // Retrieve account using account number
    public Account getAccountByNumber(String accountNumber)
            throws SQLException {

        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Account number cannot be empty."
            );
        }

        try (Connection connection = DBConnection.getConnection()) {

            return accountDAO.findByAccountNumber(
                    connection, accountNumber.trim()
            );
        }
    }

    // Retrieve all accounts belonging to a customer
    public List<Account> getCustomerAccounts(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        try (Connection connection = DBConnection.getConnection()) {

            return accountDAO.findByCustomerId(
                    connection, customerId
            );
        }
    }

    // Check account balance
    public BigDecimal getAccountBalance(int accountId)
            throws SQLException {

        Account account = getAccountById(accountId);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account does not exist."
            );
        }

        return account.getBalance();
    }

    // Check whether an account is active
    public boolean isAccountActive(int accountId)
            throws SQLException {

        Account account = getAccountById(accountId);

        return account != null
                && "ACTIVE".equalsIgnoreCase(account.getStatus());
    }

    // Retrieve account details only if account is active
    public Account getActiveAccount(int accountId)
            throws SQLException {

        Account account = getAccountById(accountId);

        if (account == null) {
            throw new IllegalArgumentException(
                    "Account does not exist."
            );
        }

        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new IllegalStateException(
                    "Account is not active."
            );
        }

        return account;
    }
}
