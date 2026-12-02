package com.newgen.lending.console;

import java.util.Scanner;

import com.newgen.lending.security.Session;

public class AdminDashboard {

    private final Scanner scanner;

    public AdminDashboard(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show(Session session) {

        while (true) {

            System.out.println("\n================================");
            System.out.println("         ADMIN DASHBOARD");
            System.out.println("================================");

            showOption(session, "USER_MANAGE",
                    "1. User Management");

            showOption(session, "BRANCH_MANAGE",
                    "2. Branch Master");

            showOption(session, "PRODUCT_RULE_MANAGE",
                    "3. Product Rules");

            showOption(session, "SYSTEM_SETTINGS_MANAGE",
                    "4. System Settings");

            showOption(session, "UTILITY_RUN",
                    "5. Utility Monitor");

            showOption(session, "REPORT_VIEW",
                    "6. Reports");

            showOption(session, "AUDIT_VIEW",
                    "7. Audit History");

            System.out.println("0. Logout");

            System.out.print("\nEnter choice: ");

            String choice = scanner.nextLine().trim();

            if ("0".equals(choice)) {
                System.out.println("Logged out.");
                return;
            }

            switch (choice) {

                case "1":
                	UserManagementMenu userMenu = new UserManagementMenu(scanner);
                	userMenu.show(session);
                    break;

                case "2":
                	BranchMenu branchMenu = new BranchMenu(scanner);
                	branchMenu.show(session);
                    break;

                case "3":
                    openModule(session, "PRODUCT_RULE_MANAGE", "Product Rules");
                    break;

                case "4":
                    openModule(session, "SYSTEM_SETTINGS_MANAGE",
                            "System Settings");
                    break;

                case "5":
                    openModule(session, "UTILITY_RUN",
                            "Utility Monitor");
                    break;

                case "6":
                    openModule(session, "REPORT_VIEW",
                            "Reports");
                    break;

                case "7":
                    openModule(session, "AUDIT_VIEW",
                            "Audit History");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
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

    private void openModule(
            Session session,
            String permission,
            String module) {

        if (!session.hasPermission(permission)) {

            System.out.println("Access denied.");
            return;
        }

        System.out.println(
            module + " module will be implemented in its respective phase."
        );
    }
}
