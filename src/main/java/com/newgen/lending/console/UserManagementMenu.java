package com.newgen.lending.console;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.newgen.lending.model.AppUser;
import com.newgen.lending.security.Session;
import com.newgen.lending.service.UserService;

public class UserManagementMenu {

    private final Scanner scanner;
    private final UserService userService;

    public UserManagementMenu(Scanner scanner) {

        this.scanner = scanner;
        this.userService = new UserService();
    }

    public void show(Session session) {

        if (session == null ||
                !session.hasPermission("USER_MANAGE")) {

            System.out.println("Access denied.");
            return;
        }

        while (true) {

            System.out.println("\n========================================");
            System.out.println("              USER MANAGEMENT");
            System.out.println("========================================");

            System.out.println("1. Create Employee Account");
            System.out.println("2. Create Customer Account");
            System.out.println("3. View All Users");
            System.out.println("4. Search User By Username");
            System.out.println("5. Activate User Account");
            System.out.println("6. Deactivate User Account");
            System.out.println("7. Reset User Password");
            System.out.println("0. Back to Admin Dashboard");

            System.out.print("\nEnter your choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        createEmployee(session);
                        break;

                    case "2":
                        createCustomer(session);
                        break;

                    case "3":
                        viewAllUsers(session);
                        break;

                    case "4":
                        searchUser(session);
                        break;

                    case "5":
                        changeStatus(session, true);
                        break;

                    case "6":
                        changeStatus(session, false);
                        break;

                    case "7":
                        resetPassword(session);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException |
                     SecurityException e) {

                System.out.println("Error: " + e.getMessage());

            } catch (SQLException e) {

                System.out.println(
                        "Database Error: " + e.getMessage());

            } catch (IllegalStateException e) {

                System.out.println(
                        "Operation Error: " + e.getMessage());
            }
        }
    }

    // 1. Create Employee

    private void createEmployee(Session session)
            throws SQLException {

        System.out.println("\n--- CREATE EMPLOYEE ACCOUNT ---");

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();

        System.out.println("\nAvailable Designations:");

        System.out.println("1. BRANCH_OFFICER");
        System.out.println("2. REVIEWER");
        System.out.println("3. CREDIT_MANAGER");
        System.out.println("4. OPERATIONS_OFFICER");

        System.out.print("Select Designation: ");

        String designationChoice =
                scanner.nextLine().trim();

        String designationCode = switch (designationChoice) {

            case "1" -> "BRANCH_OFFICER";
            case "2" -> "REVIEWER";
            case "3" -> "CREDIT_MANAGER";
            case "4" -> "OPERATIONS_OFFICER";

            default -> throw new IllegalArgumentException(
                    "Invalid designation selection.");
        };

        System.out.print("\nEnter Branch Code: ");
        String branchCode = scanner.nextLine().trim();

        System.out.print("Set Temporary Password: ");
        String password = scanner.nextLine();

        System.out.print("Confirm Password: ");
        String confirmPassword = scanner.nextLine();

        if (!password.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Passwords do not match.");
        }

        long userId = userService.createEmployee(
                session,
                username,
                fullName,
                password,
                designationCode,
                branchCode
        );

        System.out.println("\n================================");
        System.out.println("EMPLOYEE ACCOUNT CREATED!");
        System.out.println("User ID: " + userId);
        System.out.println("Username: " + username);
        System.out.println("Designation: " + designationCode);
        System.out.println("Branch: " + branchCode);
        System.out.println("================================");
    }

    // 2. Create Customer Login

    private void createCustomer(Session session)
            throws SQLException {

        System.out.println("\n--- CREATE CUSTOMER LOGIN ---");

        System.out.print("Customer ID: ");

        long customerId = readLong();

        System.out.print("Username: ");

        String username = scanner.nextLine().trim();

        System.out.print("Set Password: ");

        String password = scanner.nextLine();

        System.out.print("Confirm Password: ");

        String confirmPassword = scanner.nextLine();

        if (!password.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Passwords do not match.");
        }

        long userId = userService.createCustomerAccount(
                session,
                username,
                password,
                customerId
        );

        System.out.println("\nCustomer login created successfully!");

        System.out.println("User ID: " + userId);
        System.out.println("Username: " + username);
        System.out.println("Customer ID: " + customerId);
    }

    // 3. View All Users

    private void viewAllUsers(Session session)
            throws SQLException {

        List<AppUser> users =
                userService.getAllUsers(session);

        if (users.isEmpty()) {

            System.out.println("No users found.");
            return;
        }

        System.out.println("\n========== REGISTERED USERS ==========");

        for (AppUser user : users) {

            System.out.println(user);

            System.out.println("--------------------------------------");
        }
    }

    // 4. Search User

    private void searchUser(Session session)
            throws SQLException {

        System.out.print("\nEnter Username: ");

        String username = scanner.nextLine().trim();

        Optional<AppUser> result =
                userService.searchUser(session, username);

        if (result.isPresent()) {

            System.out.println(result.get());

        } else {

            System.out.println("User not found.");
        }
    }

    // 5 and 6. Change User Status

    private void changeStatus(
            Session session,
            boolean active) throws SQLException {

        System.out.print("\nEnter Username: ");

        String username = scanner.nextLine().trim();

        System.out.print(
                "Confirm operation? (Y/N): ");

        String confirmation =
                scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("Operation cancelled.");
            return;
        }

        userService.changeUserStatus(
                session,
                username,
                active
        );

        System.out.println(
                active
                ? "User account activated successfully."
                : "User account deactivated successfully."
        );
    }

    // 7. Reset Password

    private void resetPassword(Session session)
            throws SQLException {

        System.out.println("\n--- RESET USER PASSWORD ---");

        System.out.print("Enter Username: ");

        String username = scanner.nextLine().trim();

        System.out.print("Enter New Password: ");

        String password = scanner.nextLine();

        System.out.print("Confirm New Password: ");

        String confirmPassword = scanner.nextLine();

        if (!password.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Passwords do not match.");
        }

        userService.resetPassword(
                session,
                username,
                password
        );

        System.out.println(
                "Password reset successfully.");
    }

    // Read Numeric Input

    private long readLong() {

        String input = scanner.nextLine().trim();

        try {

            return Long.parseLong(input);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Enter a valid numeric ID.");
        }
    }
}
