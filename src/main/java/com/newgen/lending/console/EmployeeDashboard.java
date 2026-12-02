package com.newgen.lending.console;

import java.util.Scanner;

import com.newgen.lending.security.Session;

public class EmployeeDashboard {

    private final Scanner scanner;

    public EmployeeDashboard(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show(Session session) {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       EMPLOYEE DASHBOARD");
            System.out.println("================================");

            System.out.println(
                "Employee: " + session.getUser().getFullName()
            );

            System.out.println(
                "Designation: " +
                session.getUser().getDesignation()
            );

            // Display options according to employee permissions
            showOption(session, "CUSTOMER_CREATE",
                    "1. Customer Management");

            showOption(session, "LOAN_CREATE",
                    "2. Loan Applications");

            showOption(session, "REVIEW_VIEW",
                    "3. Review Queue");

            showOption(session, "CREDIT_APPROVE",
                    "4. Credit Approval");

            showOption(session, "DISBURSE",
                    "5. Disbursement");

            showOption(session, "REPORT_VIEW",
                    "6. Reports");

            System.out.println("0. Logout");

            System.out.print("\nEnter choice: ");

            String choice = scanner.nextLine().trim();

            // Logout
            if ("0".equals(choice)) {
                System.out.println("Logged out.");
                return;
            }

            // Determine required permission
            String permission = switch (choice) {

                case "1" -> "CUSTOMER_CREATE";
                case "2" -> "LOAN_CREATE";
                case "3" -> "REVIEW_VIEW";
                case "4" -> "CREDIT_APPROVE";
                case "5" -> "DISBURSE";
                case "6" -> "REPORT_VIEW";

                default -> null;
            };

            // Validate menu choice
            if (permission == null) {
                System.out.println("Invalid choice.");
                continue;
            }

            // Check employee permission
            if (!session.hasPermission(permission)) {
                System.out.println("Access denied.");
                continue;
            }

            // Navigate to selected module
            switch (choice) {

                case "1":

                    System.out.println(
                        "\nOpening Customer Management..."
                    );

                    new CustomerMenu(scanner).showMenu(session);

                    break;

                case "2":

                    System.out.println(
                        "Loan Application module coming soon."
                    );

                    break;

                case "3":

                    System.out.println(
                        "Review module coming soon."
                    );

                    break;

                case "4":

                    System.out.println(
                        "Credit Approval module coming soon."
                    );

                    break;

                case "5":

                    System.out.println(
                        "Disbursement module coming soon."
                    );

                    break;

                case "6":

                    System.out.println(
                        "Reports module coming soon."
                    );

                    break;

                default:

                    System.out.println("Invalid choice.");

            }
        }
    }

    // Display menu option only if employee has permission
    private void showOption(
            Session session,
            String permission,
            String label) {

        if (session.hasPermission(permission)) {
            System.out.println(label);
        }
    }
}
