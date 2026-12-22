package com.smartbank.controller;
import com.smartbank.database.DBConnection;
import com.smartbank.dao.CustomerDAO;
import com.smartbank.model.*;
import com.smartbank.service.AuthenticationService;
import java.sql.*;
public class AuthController {
 private final AuthenticationService auth=new AuthenticationService();
 public Session login(String username,String password)throws SQLException{
   User u=auth.authenticate(username,password); if(u==null)return null;
   Customer c=null;
   if("CUSTOMER".equalsIgnoreCase(u.getRole())) try(Connection con=DBConnection.getConnection()){c=new CustomerDAO().findByUserId(con,u.getUserId());}
   if("CUSTOMER".equalsIgnoreCase(u.getRole()) && c==null) throw new SQLException("Customer profile is missing.");
   return new Session(u,c);
 }
 public void register(String username,String email,String password,String name,String phone,String address)throws SQLException{
   auth.registerCustomer(username,email,password,name,phone,address);
 }
}
