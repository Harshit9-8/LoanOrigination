package com.newgen.lending.console;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;
import com.newgen.lending.model.LoanApplication;
import com.newgen.lending.service.LoanApplicationService;
import java.util.Scanner;
import com.newgen.lending.service.AuthService;
import com.newgen.lending.model.Customer;
import com.newgen.lending.security.Session;
import com.newgen.lending.service.CustomerService;

public class CustomerDashboard {

    private final Scanner scanner;
    private final CustomerService customerService;
    private final AuthService authService;
    private final LoanApplicationService loanApplicationService;

    public CustomerDashboard(Scanner scanner) {
        this.scanner = scanner;
        this.customerService = new CustomerService();
        this.authService = new AuthService();
        this.loanApplicationService = new LoanApplicationService();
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
                	loanApplicationMenu(session);
                    break;

                case "4":
                	viewMyApplications(session);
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
    private void loanApplicationMenu(Session session) {
        while (true) {
            System.out.println("\n================================");
            System.out.println("    LOAN APPLICATION MANAGEMENT");
            System.out.println("================================");
            System.out.println("1. Apply for a New Loan");
            System.out.println("2. Edit Draft Application");
            System.out.println("3. Submit Loan Application");
            System.out.println("0. Back to Customer Dashboard");
            System.out.print("\nEnter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createLoanApplication(session);
                    break;

                case "2":
                    editLoanApplication(session);
                    break;

                case "3":
                    submitLoanApplication(session);
                    break;

                case "0":
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
    private void createLoanApplication(Session session) {
        try {
            System.out.println("\n========== NEW LOAN APPLICATION ==========");

            System.out.println("Available Loan Products:");
            System.out.println("1. Personal Loan");
            System.out.println("2. Education Loan");

            System.out.print("Select Product: ");
            String productChoice = scanner.nextLine().trim();

            String product;

            switch (productChoice) {
                case "1":
                    product = "PERSONAL";
                    break;

                case "2":
                    product = "EDUCATION";
                    break;

                default:
                    System.out.println("Invalid loan product.");
                    return;
            }

            System.out.print("Requested Loan Amount: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

            System.out.print("Loan Tenure (in months): ");
            int tenure = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Monthly Net Income: ");
            BigDecimal income = new BigDecimal(scanner.nextLine().trim());

            System.out.print("Existing Monthly Obligations (enter 0 if none): ");
            BigDecimal obligations = new BigDecimal(scanner.nextLine().trim());

            long applicationId =
                    loanApplicationService.createDraft(
                            session,
                            product,
                            amount,
                            tenure,
                            income,
                            obligations
                    );
            LoanApplication application = loanApplicationService.getMyApplication(session, applicationId);
            System.out.println("\nLoan application saved successfully!");
            System.out.println("Application ID: " + application.getApplicationId());
            System.out.println("Application Number: " + application.getApplicationNumber());
            System.out.println("Status: " + application.getStatus());

            displayEligibility(application);

        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric input. Please enter valid numbers.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException |
                 SecurityException e) {
            System.out.println("Unable to create application: " + e.getMessage());
        }
    }
    private void viewMyApplications(Session session) {
        try {
            List<LoanApplication> applications =
                    loanApplicationService.getMyApplications(session);

            System.out.println("\n========== MY LOAN APPLICATIONS ==========");

            if (applications.isEmpty()) {
                System.out.println("You have not created any loan applications.");
                return;
            }

            for (LoanApplication application : applications) {
                displayApplication(application);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (SecurityException e) {
            System.out.println(e.getMessage());
        }
    }
    private void editLoanApplication(Session session) {
        try {
            viewMyApplications(session);

            System.out.print("\nEnter Application ID to edit: ");
            long applicationId = Long.parseLong(scanner.nextLine().trim());

            LoanApplication application =
                    loanApplicationService.getMyApplication(
                            session, applicationId
                    );

            if (!"DRAFT".equals(application.getStatus())) {
                System.out.println("Only DRAFT applications can be edited.");
                return;
            }

            System.out.println("\n========== EDIT LOAN APPLICATION ==========");
            System.out.println("Current Product: " + application.getProduct());

            System.out.println("1. Personal Loan");
            System.out.println("2. Education Loan");
            System.out.print("Select Product: ");

            String productChoice = scanner.nextLine().trim();

            String product;

            switch (productChoice) {
                case "1":
                    product = "PERSONAL";
                    break;

                case "2":
                    product = "EDUCATION";
                    break;

                default:
                    System.out.println("Invalid product.");
                    return;
            }

            System.out.print("New Requested Amount: ");
            BigDecimal amount = new BigDecimal(scanner.nextLine().trim());

            System.out.print("New Tenure (months): ");
            int tenure = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("New Monthly Net Income: ");
            BigDecimal income = new BigDecimal(scanner.nextLine().trim());

            System.out.print("New Existing Monthly Obligations: ");
            BigDecimal obligations = new BigDecimal(scanner.nextLine().trim());

            boolean updated = loanApplicationService.updateDraft(
                    session,
                    applicationId,
                    product,
                    amount,
                    tenure,
                    income,
                    obligations
            );

            if (updated) {
                System.out.println("Draft application updated successfully!");
            } else {
                System.out.println("Application could not be updated.");
            }

            LoanApplication updatedApplication =
                    loanApplicationService.getMyApplication(
                            session, applicationId
                    );

            displayEligibility(updatedApplication);

        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric input.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException |
                 SecurityException e) {
            System.out.println("Unable to edit application: " + e.getMessage());
        }
    }
    private void submitLoanApplication(Session session) {
        try {
            viewMyApplications(session);

            System.out.print("\nEnter Application ID to submit: ");
            long applicationId = Long.parseLong(scanner.nextLine().trim());

            loanApplicationService.submitApplication(
                    session,
                    applicationId
            );

            System.out.println("\nApplication submitted successfully!");
            System.out.println("Your application is now UNDER_REVIEW.");

        } catch (NumberFormatException e) {
            System.out.println("Invalid application ID.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException |
                 SecurityException e) {
            System.out.println("Submission failed: " + e.getMessage());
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
    private void displayApplication(LoanApplication application) {
        System.out.println("\n----------------------------------------");
        System.out.println("Application ID : " + application.getApplicationId());
        System.out.println("Application No : " + application.getApplicationNumber());
        System.out.println("Product        : " + application.getProduct());
        System.out.println("Amount         : Rs. " + application.getRequestedAmount());
        System.out.println("Tenure         : " + application.getTenureMonths() + " months");
        System.out.println("Monthly Income : Rs. " + application.getMonthlyIncome());
        System.out.println("Interest Rate  : " + application.getAnnualInterestRate() + "%");
        System.out.println("Proposed EMI   : Rs. " + application.getProposedEmi());
        System.out.println("FOIR           : " + application.getFoirPercentage() + "%");
        System.out.println("Eligible       : " + application.getEligible());
        System.out.println("Status         : " + application.getStatus());
        System.out.println("----------------------------------------");
    }

    private void displayEligibility(LoanApplication application) {
        System.out.println("\n========== ELIGIBILITY RESULT ==========");
        System.out.println("Proposed EMI : Rs. " + application.getProposedEmi());
        System.out.println("FOIR         : " + application.getFoirPercentage() + "%");

        if (Boolean.TRUE.equals(application.getEligible())) {
            System.out.println("Eligibility  : ELIGIBLE");
            System.out.println("You can submit this application for review.");
        } else {
            System.out.println("Eligibility  : NOT ELIGIBLE");
            System.out.println("Reason       : " + application.getEligibilityReasons());
            System.out.println("You can edit the draft application.");
        }
    }
}
