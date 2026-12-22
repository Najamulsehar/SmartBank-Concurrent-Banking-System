package com.smartbank.controller;

import com.smartbank.model.*;
import com.smartbank.service.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class AdminController {
    private final AccountManagementService accounts = new AccountManagementService();
    private final TransactionMonitoringService monitoring = new TransactionMonitoringService();
    private final AdminQueryService queries = new AdminQueryService();
    public AdminController(Session s) { if (s == null || !s.isAdmin()) throw new SecurityException("Administrator session required."); }
    public List<BankTransaction> transactions() throws SQLException { return monitoring.getAllTransactions(); }
    public List<BankTransaction> between(LocalDateTime start, LocalDateTime end) throws SQLException { return monitoring.getTransactionsBetween(start,end); }
    public List<BankTransaction> failed() throws SQLException { return monitoring.getFailedTransactions(); }
    public List<AdminQueryService.FailureAttempt> failedAttempts() throws SQLException { return queries.getFailedAttempts(); }
    public List<AdminQueryService.CustomerAccountRow> customersAndAccounts() throws SQLException { return queries.getCustomerAccounts(); }
    public List<TransactionMonitoringService.AuditEntry> audit(long id) throws SQLException { return monitoring.getTransactionAudit(id); }
    public TransactionMonitoringService.TransactionSummary summary() throws SQLException { return monitoring.getTransactionSummary(); }
    public boolean activate(int id) throws SQLException { return accounts.activateAccount(id); }
    public boolean deactivate(int id) throws SQLException { return accounts.deactivateAccount(id); }
    public Account account(int id) throws SQLException { return accounts.getAccountDetails(id); }
}
