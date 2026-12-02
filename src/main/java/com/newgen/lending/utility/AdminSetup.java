package com.newgen.lending.utility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.Scanner;

import com.newgen.lending.config.DBConnection;
import com.newgen.lending.security.PasswordUtil;

public class AdminSetup {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in);
             Connection con = DBConnection.getConnection()) {

            String checkSql = """
                SELECT COUNT(*)
                FROM APP_USER u
                JOIN ROLE r ON u.role_id = r.role_id
                WHERE r.role_name = 'ADMIN'
                """;

            try (PreparedStatement ps =
                    con.prepareStatement(checkSql);
                 ResultSet rs = ps.executeQuery()) {

                rs.next();

                if (rs.getInt(1) > 0) {
                    System.out.println(
                        "An ADMIN account already exists."
                    );
                    return;
                }
            }

            System.out.println("===== INITIAL ADMIN SETUP =====");

            System.out.print("Enter admin username: ");
            String username = scanner.nextLine().trim();

            System.out.print("Enter full name: ");
            String fullName = scanner.nextLine().trim();

            System.out.print("Enter password: ");
            char[] password = readPassword(scanner);

            System.out.print("Confirm password: ");
            char[] confirmPassword = readPassword(scanner);

            try {
                if (!Arrays.equals(password, confirmPassword)) {
                    System.out.println("Passwords do not match.");
                    return;
                }

                if (password.length < 8) {
                    System.out.println(
                        "Password must contain at least 8 characters."
                    );
                    return;
                }

                String plainPassword = new String(password);

                String hash =
                    PasswordUtil.hashPassword(plainPassword);

                String insertSql = """
                    INSERT INTO APP_USER
                    (username, full_name, password_hash, role_id)
                    SELECT ?, ?, ?, role_id
                    FROM ROLE
                    WHERE role_name = 'ADMIN'
                    """;

                try (PreparedStatement ps =
                        con.prepareStatement(insertSql)) {

                    ps.setString(1, username);
                    ps.setString(2, fullName);
                    ps.setString(3, hash);

                    int rows = ps.executeUpdate();

                    if (rows == 1) {
                        System.out.println(
                            "ADMIN account created successfully!"
                        );
                    } else {
                        System.out.println(
                            "Admin account could not be created."
                        );
                    }
                }

            } finally {
                Arrays.fill(password, '\0');
                Arrays.fill(confirmPassword, '\0');
            }

        } catch (Exception e) {
            System.out.println(
                "Admin setup failed: " + e.getMessage()
            );
        }
    }

    private static char[] readPassword(Scanner scanner) {

        if (System.console() != null) {
            return System.console().readPassword();
        }

        // Eclipse console fallback
        System.out.println("(Password input will be visible in Eclipse)");
        return scanner.nextLine().toCharArray();
    }
}
