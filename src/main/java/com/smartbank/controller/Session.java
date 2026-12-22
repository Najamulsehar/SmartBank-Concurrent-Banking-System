package com.smartbank.controller;
import com.smartbank.model.User;
import com.smartbank.model.Customer;
public final class Session {
    private final User user; private final Customer customer;
    public Session(User user, Customer customer){this.user=user;this.customer=customer;}
    public User getUser(){return user;} public Customer getCustomer(){return customer;}
    public boolean isAdmin(){return user!=null && "ADMIN".equalsIgnoreCase(user.getRole());}
}
