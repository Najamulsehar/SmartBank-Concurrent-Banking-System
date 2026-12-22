package com.smartbank;

import com.smartbank.service.AuthenticationService;
import java.io.Console;
import java.util.Arrays;

/**
 * Utility for generating a PBKDF2 password hash for an administrator account.
 * Run from a terminal so the password can be entered without being echoed.
 */
public final class GenerateAdminHash {

    private GenerateAdminHash() {
    }

    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) {
            System.err.println("Run this utility from a terminal/command prompt so the password is not echoed.");
            System.exit(1);
        }

        char[] password = console.readPassword("Enter the new admin password: ");
        char[] confirmation = console.readPassword("Confirm the admin password: ");

        try {
            if (password == null || password.length == 0
                    || !Arrays.equals(password, confirmation)) {
                System.err.println("Passwords are empty or do not match.");
                System.exit(1);
            }

            String hash = AuthenticationService.hashPassword(new String(password));
            System.out.println("Generated PBKDF2-SHA256 hash (copy this into 03_demo_admin.sql):");
            System.out.println(hash);
        } finally {
            if (password != null) Arrays.fill(password, '\0');
            if (confirmation != null) Arrays.fill(confirmation, '\0');
        }
    }
}
