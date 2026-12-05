package com.newgen.lending.console;
import java.sql.SQLException;
import java.util.Scanner;
import com.newgen.lending.service.AuthService;
import com.newgen.lending.model.Customer;
import com.newgen.lending.security.Session;
import com.newgen.lending.service.CustomerService;

public class CustomerDashboard {

    private final Scanner scanner;
    private final CustomerService customerService;
    private final AuthService authService;

    public CustomerDashboard(Scanner scanner) {
        this.scanner = scanner;
        this.customerService = new CustomerService();
        this.authService = new AuthService();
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

            showOption(session, "OWN_EMI_VIEW",
                    "5. My EMI Details");

            showOption(session, "OWN_PAYOUT_VIEW",
                    "6. Payout Details");
            System.out.println("7. Change Password");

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
                case "5" -> "OWN_EMI_VIEW";
                case "6" -> "OWN_PAYOUT_VIEW";
                default -> null;
            };

            if (permission == null && !choice.equals("7")) {
                System.out.println("Invalid choice.");
                continue;
            }

            if (!choice.equals("7") && !session.hasPermission(permission)) {
                System.out.println("Access denied.");
                continue;
            }

            switch (choice) {

                case "1":
                    viewMyProfile(session);
                    break;

                case "2":
                    System.out.println(
                        "EMI Calculator will be implemented in its respective phase."
                    );
                    break;

                case "3":
                    System.out.println(
                        "Loan Application will be implemented in its respective phase."
                    );
                    break;

                case "4":
                    System.out.println(
                        "My Applications will be implemented in its respective phase."
                    );
                    break;

                case "5":
                    System.out.println(
                        "My EMI Details will be implemented in its respective phase."
                    );
                    break;

                case "6":
                    System.out.println(
                        "Payout Details will be implemented in its respective phase."
                    );
                    break;
                case "7":
                    changePassword(session);
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void viewMyProfile(Session session) {

        try {

            Customer customer = customerService.getOwnProfile(session);

            System.out.println("\n================================");
            System.out.println("        MY PROFILE & KYC");
            System.out.println("================================");

            System.out.println("Customer ID : " + customer.getCustomerId());
            System.out.println("Name        : " + customer.getFullName());
            System.out.println("DOB         : " + customer.getDateOfBirth());
            System.out.println("Mobile      : " + customer.getMobile());
            System.out.println("Address     : " + customer.getAddress());
            System.out.println("KYC Details : " + customer.getKycDetails());

            System.out.println("================================");

        } catch (SQLException e) {

            System.out.println(
                "Database error while fetching profile: " + e.getMessage()
            );

        } catch (SecurityException | IllegalArgumentException e) {

            System.out.println(e.getMessage());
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
    private void changePassword(Session session) {

        try {
            System.out.println("\n========== CHANGE PASSWORD ==========");

            System.out.print("Enter Current Password: ");
            String currentPassword = scanner.nextLine();

            System.out.print("Enter New Password: ");
            String newPassword = scanner.nextLine();

            System.out.print("Confirm New Password: ");
            String confirmPassword = scanner.nextLine();

            if (!newPassword.equals(confirmPassword)) {
                System.out.println("New password and confirmation do not match.");
                return;
            }

            authService.changeOwnPassword(
                    session,
                    currentPassword,
                    newPassword
            );

            System.out.println("Password changed successfully!");

        } catch (IllegalArgumentException | SecurityException e) {
            System.out.println("Password change failed: " + e.getMessage());

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
