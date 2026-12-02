package com.newgen.lending.console;

import java.util.Scanner;

import com.newgen.lending.security.Session;

public class CustomerDashboard {

    private final Scanner scanner;

    public CustomerDashboard(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show(Session session) {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       CUSTOMER DASHBOARD");
            System.out.println("================================");

            System.out.println(
                "Welcome, " + session.getUser().getFullName()
            );

            showOption(session, "CUSTOMER_PROFILE_VIEW",
                    "1. My Profile & KYC");

            showOption(session, "EMI_CALCULATE",
                    "2. EMI Calculator");

            showOption(session, "OWN_LOAN_APPLY",
                    "3. Apply for Loan");

            showOption(session, "OWN_APPLICATIONS_VIEW",
                    "4. My Applications");

            showOption(session, "OWN_PAYOUT_VIEW",
                    "5. Payout Details");

            System.out.println("0. Logout");

            System.out.print("\nEnter choice: ");

            String choice = scanner.nextLine().trim();

            if ("0".equals(choice)) {
                System.out.println("Logged out.");
                return;
            }

            String permission = switch (choice) {
                case "1" -> "CUSTOMER_PROFILE_VIEW";
                case "2" -> "EMI_CALCULATE";
                case "3" -> "OWN_LOAN_APPLY";
                case "4" -> "OWN_APPLICATIONS_VIEW";
                case "5" -> "OWN_PAYOUT_VIEW";
                default -> null;
            };

            if (permission == null) {
                System.out.println("Invalid choice.");
                continue;
            }

            if (!session.hasPermission(permission)) {
                System.out.println("Access denied.");
                continue;
            }

            System.out.println(
                "Selected module will be implemented in its respective phase."
            );
        }
    }

    private void showOption(
            Session session,
            String permission,
            String label) {

        if (session.hasPermission(permission)) {
            System.out.println(label);
        }
    }
}