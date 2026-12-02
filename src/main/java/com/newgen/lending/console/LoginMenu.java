package com.newgen.lending.console;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

import com.newgen.lending.model.AppUser;
import com.newgen.lending.security.Session;
import com.newgen.lending.service.AuthService;

public class LoginMenu {

    private final Scanner scanner;
    private final AuthService authService;

    public LoginMenu(Scanner scanner) {

        this.scanner = scanner;
        this.authService = new AuthService();
    }

    public void start() {

        while (true) {

            System.out.println("\n====================================");
            System.out.println("     MINI LOAN ORIGINATION SYSTEM");
            System.out.println("====================================");

            System.out.println("1. Login");
            System.out.println("0. Exit");

            System.out.print("\nEnter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    login();
                    break;

                case "0":
                    System.out.println("Application closed.");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void login() {

        System.out.println("\n========== USER LOGIN ==========");

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {

            Optional<Session> result =
                    authService.login(username, password);

            if (result.isEmpty()) {

                System.out.println(
                    "Invalid credentials or inactive account."
                );

                return;
            }

            Session session = result.get();

            AppUser user = session.getUser();

            System.out.println("\nLogin successful!");

            System.out.println(
                "Welcome, " + user.getFullName()
            );

            System.out.println(
                "Role: " + user.getRole()
            );

            if (user.getDesignation() != null) {

                System.out.println(
                    "Designation: " + user.getDesignation()
                );
            }

            DashboardRouter.route(session, scanner);

        } catch (SQLException e) {

            System.out.println(
                "Login database error: " + e.getMessage()
            );

        }
    }
}