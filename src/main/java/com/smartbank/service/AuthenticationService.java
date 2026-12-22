
package com.smartbank.service;

import com.smartbank.dao.UserDAO;
import com.smartbank.dao.CustomerDAO;
import com.smartbank.database.DBConnection;
import com.smartbank.model.User;
import com.smartbank.model.Customer;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;
import java.sql.Connection;
import java.sql.SQLException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthenticationService {

    private final UserDAO userDAO;
    private final CustomerDAO customerDAO;

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final SecureRandom RANDOM = new SecureRandom();

    public AuthenticationService() {
        this.userDAO = new UserDAO();
        this.customerDAO = new CustomerDAO();
    }

    // Authenticate an existing user.
    public User authenticate(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            return null;
        }

        try (Connection connection = DBConnection.getConnection()) {

            User user = userDAO.findByUsername(
                    connection, username.trim()
            );

            if (user == null) {
                return null;
            }

            if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                return null;
            }

            if (!verifyPassword(password, user.getPasswordHash())) {
                return null;
            }

            user.setPasswordHash(null);

            return user;
        }
    }

    // Register a new customer using one database transaction.
    public User registerCustomer(
            String username,
            String email,
            String password,
            String fullName,
            String phone,
            String address
    ) throws SQLException {

        // Validate required fields.
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }

        username = username.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        fullName = fullName.trim();

        if (username.length() > 50) {
            throw new IllegalArgumentException(
                    "Username cannot exceed 50 characters."
            );
        }

        if (email.length() > 100) {
            throw new IllegalArgumentException(
                    "Email cannot exceed 100 characters."
            );
        }

        if (fullName.length() > 100) {
            throw new IllegalArgumentException(
                    "Full name cannot exceed 100 characters."
            );
        }

        if (phone != null && phone.length() > 20) {
            throw new IllegalArgumentException(
                    "Phone cannot exceed 20 characters."
            );
        }

        if (address != null && address.length() > 255) {
            throw new IllegalArgumentException(
                    "Address cannot exceed 255 characters."
            );
        }

        String passwordHash = hashPassword(password);

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // Check existing username.
                if (userDAO.findByUsername(connection, username) != null) {
                    throw new IllegalArgumentException(
                            "Username already exists."
                    );
                }

                // Check existing email.
                if (userDAO.findByEmail(connection, email) != null) {
                    throw new IllegalArgumentException(
                            "Email already exists."
                    );
                }

                // Create user.
                User user = new User();

                user.setUsername(username);
                user.setEmail(email);
                user.setPasswordHash(passwordHash);
                user.setRole("CUSTOMER");
                user.setStatus("ACTIVE");

                if (!userDAO.createUser(connection, user)) {
                    throw new SQLException("User registration failed.");
                }

                // Generated user ID is now available.
                Customer customer = new Customer();

                customer.setUserId(user.getUserId());
                customer.setFullName(fullName);
                customer.setPhone(
                        phone == null || phone.isBlank()
                                ? null : phone.trim()
                );
                customer.setAddress(
                        address == null || address.isBlank()
                                ? null : address.trim()
                );

                if (!customerDAO.createCustomer(connection, customer)) {
                    throw new SQLException(
                            "Customer profile creation failed."
                    );
                }

                // Both inserts succeeded.
                connection.commit();

                // Never return the password hash.
                user.setPasswordHash(null);

                return user;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;
            }

        }
    }

    // Generate a secure password hash.
    public static String hashPassword(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty."
            );
        }

        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);

        try {
            byte[] hash = generateHash(password, salt, ITERATIONS);

            return "PBKDF2-SHA256$"
                    + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                    "Password hashing failed.", e
            );
        }
    }

    // Verify entered password against stored hash.
    private boolean verifyPassword(String password, String storedHash) {

        if (storedHash == null) {
            return false;
        }

        try {
            String[] parts = storedHash.split("\\$");

            if (parts.length != 4
                    || !"PBKDF2-SHA256".equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100000 || iterations > 1000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH
                    || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = generateHash(
                    password, salt, iterations
            );

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (GeneralSecurityException
                 | IllegalArgumentException e) {
            return false;
        }
    }

    // PBKDF2 password hashing implementation.
    private static byte[] generateHash(
            String password, byte[] salt, int iterations)
            throws GeneralSecurityException {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }
}
