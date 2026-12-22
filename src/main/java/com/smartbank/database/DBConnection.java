package com.smartbank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centralized JDBC connection configuration for SmartBank. */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/smartbank_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private DBConnection() {
        // Utility class; do not instantiate.
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("smartbank.db.url", "SMARTBANK_DB_URL", DEFAULT_URL);
        String user = setting("smartbank.db.user", "SMARTBANK_DB_USER", "smartbank_app");
        String password = setting("smartbank.db.password", "SMARTBANK_DB_PASSWORD", null);

        if (password == null || password.isBlank()) {
            throw new SQLException(
                    "Database password is not configured. Set SMARTBANK_DB_PASSWORD "
                    + "or the smartbank.db.password system property.");
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String property, String environment,
                                  String defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(environment);
        }
        if (value == null || value.isBlank()) {
            value = defaultValue;
        }
        return value;
    }
}
