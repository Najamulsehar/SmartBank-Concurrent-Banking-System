
package com.smartbank.service;

import com.smartbank.dao.UserDAO;
import com.smartbank.dao.CustomerDAO;
import com.smartbank.database.DBConnection;
import com.smartbank.model.User;
import com.smartbank.model.Customer;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegistrationRollbackTest {

    @Test
    void testRegistrationRollback() throws Exception {

        UserDAO userDAO = new UserDAO();
        CustomerDAO customerDAO = new CustomerDAO();

        String unique = UUID.randomUUID()
                .toString().replace("-", "");

        String username = "rollback_" + unique;
        String email = "rollback_" + unique + "@example.com";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // Step 1: Insert a temporary user.
                User user = new User();

                user.setUsername(username);
                user.setEmail(email);
                user.setPasswordHash(
                        AuthenticationService.hashPassword("Test@123")
                );
                user.setRole("CUSTOMER");
                user.setStatus("ACTIVE");

                assertTrue(userDAO.createUser(connection, user));
                assertTrue(user.getUserId() > 0);

                System.out.println("PASS: Temporary user inserted");

                // Step 2: Force customer insertion failure.
                // This user ID does not exist.
                Customer customer = new Customer();

                customer.setUserId(Integer.MAX_VALUE);
                customer.setFullName("Rollback Test Customer");
                customer.setPhone("03001234567");
                customer.setAddress("Karachi");

                assertThrows(SQLException.class, () ->
                        customerDAO.createCustomer(connection, customer)
                );

                System.out.println(
                        "PASS: Foreign key violation detected"
                );

                // Step 3: Roll back the entire transaction.
                connection.rollback();

                System.out.println("PASS: Transaction rolled back");

            } catch (Exception e) {

                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }
        }

        // Step 4: Verify the temporary user was removed.
        try (Connection connection = DBConnection.getConnection()) {

            assertNull(
                    userDAO.findByUsername(connection, username),
                    "User should not exist after rollback."
            );
        }

        System.out.println(
                "PASS: User record removed after rollback"
        );

        System.out.println(
                "ALL ROLLBACK TESTS PASSED"
        );
    }
}
