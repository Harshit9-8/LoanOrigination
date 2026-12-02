package com.newgen.lending.console;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.newgen.lending.model.Branch;
import com.newgen.lending.security.Session;
import com.newgen.lending.service.BranchService;

public class BranchMenu {

    private final Scanner scanner;
    private final BranchService branchService;

    public BranchMenu(Scanner scanner) {

        this.scanner = scanner;
        this.branchService = new BranchService();
    }

    public void show(Session session) {

        if (session == null ||
                !session.hasPermission("BRANCH_MANAGE")) {

            System.out.println("Access denied.");
            return;
        }

        while (true) {

            System.out.println("\n========================================");
            System.out.println("               BRANCH MASTER");
            System.out.println("========================================");

            System.out.println("1. Add New Branch");
            System.out.println("2. View All Branches");
            System.out.println("3. Search Branch By Code");
            System.out.println("4. Update Branch Details");
            System.out.println("5. Activate Branch");
            System.out.println("6. Deactivate Branch");
            System.out.println("0. Back to Admin Dashboard");

            System.out.print("\nEnter your choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        addBranch(session);
                        break;

                    case "2":
                        viewAllBranches(session);
                        break;

                    case "3":
                        searchBranch(session);
                        break;

                    case "4":
                        updateBranch(session);
                        break;

                    case "5":
                        changeStatus(session, true);
                        break;

                    case "6":
                        changeStatus(session, false);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException |
                     SecurityException e) {

                System.out.println(
                        "Error: " + e.getMessage());

            } catch (SQLException e) {

                System.out.println(
                        "Database Error: " + e.getMessage());
            }
        }
    }

    // 1. Add Branch

    private void addBranch(Session session)
            throws SQLException {

        System.out.println("\n--- ADD NEW BRANCH ---");

        System.out.print("Enter Branch Code: ");
        String code = scanner.nextLine().trim();

        System.out.print("Enter Branch Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter Address: ");
        String address = scanner.nextLine().trim();

        System.out.print("Enter City: ");
        String city = scanner.nextLine().trim();

        Branch branch = new Branch(
                code,
                name,
                address,
                city
        );

        long id = branchService.addBranch(session, branch);

        System.out.println("\nBranch added successfully!");
        System.out.println("Generated Branch ID: " + id);
    }

    // 2. View All Branches

    private void viewAllBranches(Session session)
            throws SQLException {

        List<Branch> branches =
                branchService.getAllBranches(session);

        if (branches.isEmpty()) {

            System.out.println("No branches found.");
            return;
        }

        System.out.println("\n========== ALL BRANCHES ==========");

        for (Branch branch : branches) {

            System.out.println(branch);
            System.out.println("----------------------------------");
        }
    }

    // 3. Search Branch

    private void searchBranch(Session session)
            throws SQLException {

        System.out.print("\nEnter Branch Code: ");

        String code = scanner.nextLine().trim();

        Optional<Branch> result =
                branchService.findByCode(session, code);

        if (result.isPresent()) {

            System.out.println(result.get());

        } else {

            System.out.println("Branch not found.");
        }
    }

    // 4. Update Branch

    private void updateBranch(Session session)
            throws SQLException {

        System.out.println("\n--- UPDATE BRANCH ---");

        System.out.print("Enter Branch Code: ");

        String code = scanner.nextLine().trim();

        Optional<Branch> result =
                branchService.findByCode(session, code);

        if (result.isEmpty()) {

            System.out.println("Branch not found.");
            return;
        }

        Branch existing = result.get();

        System.out.println("\nCurrent Branch Details:");
        System.out.println(existing);

        System.out.println(
                "\nEnter new details (press Enter to keep existing value).");

        System.out.print("Branch Name [" +
                existing.getBranchName() + "]: ");

        String name = scanner.nextLine().trim();

        if (name.isBlank()) {
            name = existing.getBranchName();
        }

        System.out.print("Address [" +
                existing.getAddress() + "]: ");

        String address = scanner.nextLine().trim();

        if (address.isBlank()) {
            address = existing.getAddress();
        }

        System.out.print("City [" +
                existing.getCity() + "]: ");

        String city = scanner.nextLine().trim();

        if (city.isBlank()) {
            city = existing.getCity();
        }

        Branch updated = new Branch(
                code,
                name,
                address,
                city
        );

        boolean success =
                branchService.updateBranch(session, updated);

        if (success) {

            System.out.println(
                    "Branch details updated successfully.");

        } else {

            System.out.println(
                    "No changes were made to the branch.");
        }
    }

    // 5 and 6. Activate / Deactivate

    private void changeStatus(
            Session session,
            boolean active) throws SQLException {

        System.out.print("\nEnter Branch Code: ");

        String code = scanner.nextLine().trim();

        System.out.print(
                "Are you sure? (Y/N): ");

        String confirmation =
                scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("Operation cancelled.");
            return;
        }

        boolean success =
                branchService.changeBranchStatus(
                        session,
                        code,
                        active
                );

        if (success) {

            System.out.println(
                    active
                    ? "Branch activated successfully."
                    : "Branch deactivated successfully."
            );
        }
    }
}
