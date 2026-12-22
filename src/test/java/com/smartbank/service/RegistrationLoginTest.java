
package com.smartbank.service;

import com.smartbank.dao.CustomerDAO;
import com.smartbank.dao.UserDAO;
import com.smartbank.database.DBConnection;
import com.smartbank.model.Customer;
import com.smartbank.model.User;

import java.sql.Connection;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationLoginTest {

    @Test
    void testRegistrationAndAuthentication() throws Exception {

        AuthenticationService auth = new AuthenticationService();

        UserDAO userDAO = new UserDAO();
        CustomerDAO customerDAO = new CustomerDAO();

        String unique = UUID.randomUUID()
                .toString().substring(0, 8);

        String username = "test_" + unique;
        String email = "test_" + unique + "@example.com";
        String password = "SmartBank@123";

        // 1. Register a customer.
        User registered = auth.registerCustomer(
                username,
                email,
                password,
                "Stage Nine Test Customer",
                "03001234567",
                "Karachi, Pakistan"
        );

        assertNotNull(registered);
        assertTrue(registered.getUserId() > 0);
        assertEquals(username, registered.getUsername());
        assertEquals("CUSTOMER", registered.getRole());
        assertEquals("ACTIVE", registered.getStatus());
        assertNull(registered.getPasswordHash());

        System.out.println("PASS: Customer registration");

        // 2. Verify customer profile was saved.
        try (Connection connection = DBConnection.getConnection()) {

            User savedUser = userDAO.findById(
                    connection, registered.getUserId()
            );

            assertNotNull(savedUser);
            assertEquals(username, savedUser.getUsername());
            assertNotNull(savedUser.getPasswordHash());

            Customer savedCustomer = customerDAO.findByUserId(
                    connection, registered.getUserId()
            );

            assertNotNull(savedCustomer);
            assertEquals(
                    "Stage Nine Test Customer",
                    savedCustomer.getFullName()
            );

            assertTrue(savedCustomer.getCustomerId() > 0);

            System.out.println("PASS: User and customer records saved");
        }

        // 3. Correct password login.
        User login = auth.authenticate(username, password);

        assertNotNull(login);
        assertEquals(username, login.getUsername());
        assertNull(login.getPasswordHash());

        System.out.println("PASS: Correct password login");

        // 4. Incorrect password.
        User wrongLogin = auth.authenticate(
                username, "WrongPassword123"
        );

        assertNull(wrongLogin);

        System.out.println("PASS: Incorrect password rejected");

        // 5. Empty credentials.
        assertNull(auth.authenticate("", password));
        assertNull(auth.authenticate(username, ""));

        System.out.println("PASS: Empty credentials rejected");

        // 6. Duplicate username rejected.
        assertThrows(IllegalArgumentException.class, () ->
                auth.registerCustomer(
                        username,
                        "another_" + unique + "@example.com",
                        password,
                        "Duplicate Username",
                        null,
                        null
                )
        );

        System.out.println("PASS: Duplicate username rejected");

        // 7. Duplicate email rejected.
        assertThrows(IllegalArgumentException.class, () ->
                auth.registerCustomer(
                        "another_" + unique,
                        email,
                        password,
                        "Duplicate Email",
                        null,
                        null
                )
        );

        System.out.println("PASS: Duplicate email rejected");

        // 8. Inactive user cannot log in.
        try (Connection connection = DBConnection.getConnection()) {

            assertTrue(userDAO.updateStatus(
                    connection,
                    registered.getUserId(),
                    "INACTIVE"
            ));
        }

        try {
            assertNull(auth.authenticate(username, password));
            System.out.println("PASS: Inactive user login rejected");

        } finally {
            // Restore test user to ACTIVE.
            try (Connection connection = DBConnection.getConnection()) {
                userDAO.updateStatus(
                        connection,
                        registered.getUserId(),
                        "ACTIVE"
                );
            }
        }

        System.out.println("================================");
        System.out.println("ALL STAGE 9 TESTS PASSED");
        System.out.println("================================");
    }
}
