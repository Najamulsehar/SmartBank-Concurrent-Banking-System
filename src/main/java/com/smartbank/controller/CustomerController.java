package com.smartbank.controller;
import com.smartbank.model.*;
import com.smartbank.service.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
public class CustomerController {
 private final Session session; private final AccountService accounts=new AccountService();
 private final AccountManagementService management=new AccountManagementService();
 private final TransactionService transactions=new TransactionService();
 private final TransactionQueryService history=new TransactionQueryService();
 public CustomerController(Session s){if(s==null||s.isAdmin())throw new SecurityException("Customer session required.");session=s;}
 public List<Account> accounts()throws SQLException{return management.getCustomerAccounts(session.getCustomer().getCustomerId());}
 public Account createAccount(String type)throws SQLException{return management.createAccount(session.getCustomer().getCustomerId(),type);}
 public BankTransaction deposit(int account,BigDecimal amount,String desc)throws SQLException{ownedActive(account);return transactions.deposit(account,amount,desc);}
 public BankTransaction withdraw(int account,BigDecimal amount,String desc)throws SQLException{ownedActive(account);return transactions.withdraw(account,amount,desc);}
 public BankTransaction transfer(int from,int to,BigDecimal amount,String desc)throws SQLException{ownedActive(from);accounts.getActiveAccount(to);return transactions.transfer(from,to,amount,desc);}
 public List<BankTransaction> history(int account)throws SQLException{owned(account);return history.getAccountTransactions(account);}
 public Customer customer(){return session.getCustomer();}
 private Account owned(int id)throws SQLException{for(Account a:accounts())if(a.getAccountId()==id)return a;throw new SecurityException("This account does not belong to your profile.");}
 private void ownedActive(int id)throws SQLException{Account a=owned(id);if(!"ACTIVE".equalsIgnoreCase(a.getStatus()))throw new IllegalStateException("Account is not active.");}
}
