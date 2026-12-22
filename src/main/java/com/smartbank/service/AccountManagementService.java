package com.smartbank.service;

import com.smartbank.dao.AccountDAO;
import com.smartbank.dao.CustomerDAO;
import com.smartbank.database.DBConnection;
import com.smartbank.model.Account;
import com.smartbank.model.Customer;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class AccountManagementService {

    private final AccountDAO accountDAO = new AccountDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    // ==========================================
    // CREATE NEW BANK ACCOUNT
    // ==========================================

    public Account createAccount(
            int customerId,
            String accountType) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        if (accountType == null) {
            throw new IllegalArgumentException(
                    "Account type must be SAVINGS or CURRENT.");
        }
        accountType = accountType.trim().toUpperCase(java.util.Locale.ROOT);
        if (!accountType.equals("SAVINGS") && !accountType.equals("CURRENT")) {
            throw new IllegalArgumentException(
                    "Account type must be SAVINGS or CURRENT.");
        }

        try (Connection connection = DBConnection.getConnection()) {

            Customer customer =
                    customerDAO.findById(connection, customerId);

            if (customer == null) {
                throw new IllegalArgumentException(
                        "Customer does not exist.");
            }

            Account account = new Account();

            account.setCustomerId(customerId);
            account.setAccountNumber(generateAccountNumber());
            account.setAccountType(accountType);
            account.setBalance(new BigDecimal("0.00"));

            // New accounts require administrative activation.
            account.setStatus("PENDING");

            boolean created =
                    accountDAO.createAccount(connection, account);

            if (!created) {
                throw new SQLException(
                        "Account creation failed.");
            }

            return account;
        }
    }

    // ==========================================
    // GET ACCOUNT DETAILS
    // ==========================================

    public Account getAccountDetails(
            int accountId) throws SQLException {

        if (accountId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account ID.");
        }

        try (Connection connection = DBConnection.getConnection()) {

            Account account =
                    accountDAO.findById(connection, accountId);

            if (account == null) {
                throw new IllegalArgumentException(
                        "Account not found.");
            }

            return account;
        }
    }

    // ==========================================
    // GET ALL CUSTOMER ACCOUNTS
    // ==========================================

    public List<Account> getCustomerAccounts(
            int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        try (Connection connection = DBConnection.getConnection()) {

            Customer customer =
                    customerDAO.findById(connection, customerId);

            if (customer == null) {
                throw new IllegalArgumentException(
                        "Customer not found.");
            }

            return accountDAO.findByCustomerId(
                    connection, customerId);
        }
    }

    // ==========================================
    // ACTIVATE ACCOUNT
    // ==========================================

    public boolean activateAccount(
            int accountId) throws SQLException {

        return changeAccountStatus(accountId, "ACTIVE");
    }

    // ==========================================
    // DEACTIVATE ACCOUNT
    // ==========================================

    public boolean deactivateAccount(
            int accountId) throws SQLException {

        return changeAccountStatus(accountId, "INACTIVE");
    }

    // ==========================================
    // CHANGE ACCOUNT STATUS
    // ==========================================

    private boolean changeAccountStatus(
            int accountId,
            String newStatus) throws SQLException {

        if (accountId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account ID.");
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Account account;
                String lockSql = "SELECT * FROM accounts WHERE account_id = ? FOR UPDATE";
                try (var ps = connection.prepareStatement(lockSql)) {
                    ps.setInt(1, accountId);
                    try (var rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Account not found.");
                        }
                        account = new Account();
                        account.setAccountId(rs.getInt("account_id"));
                        account.setBalance(rs.getBigDecimal("balance"));
                        account.setStatus(rs.getString("status"));
                    }
                }

                if (newStatus.equals(account.getStatus())) {
                    throw new IllegalStateException("Account already has this status.");
                }
                if ("INACTIVE".equals(newStatus)
                        && account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
                    throw new IllegalStateException(
                            "An account must have a zero balance before it can be deactivated.");
                }
                if (!accountDAO.updateStatus(connection, accountId, newStatus)) {
                    throw new SQLException("Account status update failed.");
                }
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    ex.addSuppressed(rollbackFailure);
                }
                throw ex;
            }
        }
    }

    // ==========================================
    // GET CUSTOMER DETAILS
    // ==========================================

    public Customer getCustomerDetails(
            int customerId) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        try (Connection connection = DBConnection.getConnection()) {

            Customer customer =
                    customerDAO.findById(connection, customerId);

            if (customer == null) {
                throw new IllegalArgumentException(
                        "Customer not found.");
            }

            return customer;
        }
    }

    // ==========================================
    // UPDATE CUSTOMER DETAILS
    // ==========================================

    public boolean updateCustomerDetails(
            int customerId,
            String fullName,
            String phone,
            String address) throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required.");
        }

        try (Connection connection = DBConnection.getConnection()) {

            Customer customer =
                    customerDAO.findById(connection, customerId);

            if (customer == null) {
                throw new IllegalArgumentException(
                        "Customer not found.");
            }

            customer.setFullName(fullName.trim());
            customer.setPhone(phone);
            customer.setAddress(address);

            return customerDAO.updateCustomer(
                    connection, customer);
        }
    }

    // ==========================================
    // GENERATE ACCOUNT NUMBER
    // ==========================================

    private String generateAccountNumber() {

        String uniquePart = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 18)
                .toUpperCase();

        return "SB" + uniquePart;
    }
}