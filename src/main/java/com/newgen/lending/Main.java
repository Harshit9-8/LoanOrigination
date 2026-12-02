package com.newgen.lending;

import java.sql.Connection;
import java.util.Scanner;

import com.newgen.lending.config.DBConnection;
import com.newgen.lending.console.LoginMenu;

public class Main {

    public static void main(String[] args) {

        System.out.println("\n====================================");
        System.out.println("    MINI LOAN ORIGINATION SYSTEM");
        System.out.println("====================================");

        // Verify database connectivity
        try (Connection con = DBConnection.getConnection()) {

            System.out.println(
                "Database: " + con.getCatalog()
            );

            System.out.println(
                "Database connection successful!"
            );

        } catch (Exception e) {

            System.out.println(
                "Database connection failed: " + e.getMessage()
            );

            return;
        }

        // Start login system
        try (Scanner scanner = new Scanner(System.in)) {

            LoginMenu loginMenu = new LoginMenu(scanner);

            loginMenu.start();
        }
    }
}
