
package com.smartbank.dao;

import com.smartbank.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class CustomerDAO {

    public boolean createCustomer(Connection connection, Customer customer)
            throws SQLException {

        String sql = """
                INSERT INTO customers
                (user_id, full_name, phone, address)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, customer.getUserId());
            ps.setString(2, customer.getFullName());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getAddress());

            int rows = ps.executeUpdate();

            if (rows != 1) {
                return false;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setCustomerId(keys.getInt(1));
                    return true;
                }
            }

            throw new SQLException("Customer ID was not generated.");
        }
    }

    public Customer findById(Connection connection, int customerId)
            throws SQLException {

        String sql = """
                SELECT * FROM customers
                WHERE customer_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        }

        return null;
    }

    public Customer findByUserId(Connection connection, int userId)
            throws SQLException {

        String sql = """
                SELECT * FROM customers
                WHERE user_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        }

        return null;
    }

    public boolean updateCustomer(Connection connection, Customer customer)
            throws SQLException {

        String sql = """
                UPDATE customers
                SET full_name = ?, phone = ?, address = ?
                WHERE customer_id = ?
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getAddress());
            ps.setInt(4, customer.getCustomerId());

            return ps.executeUpdate() == 1;
        }
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {

        Timestamp timestamp = rs.getTimestamp("created_at");

        Customer customer = new Customer();

        customer.setCustomerId(rs.getInt("customer_id"));
        customer.setUserId(rs.getInt("user_id"));
        customer.setFullName(rs.getString("full_name"));
        customer.setPhone(rs.getString("phone"));
        customer.setAddress(rs.getString("address"));

        if (timestamp != null) {
            customer.setCreatedAt(timestamp.toLocalDateTime());
        }

        return customer;
    }
}
