package com.newgen.lending.console;

import com.newgen.lending.model.Customer;
import com.newgen.lending.security.Session;
import com.newgen.lending.service.CustomerService;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class CustomerMenu {

    private final Scanner scanner;
    private final CustomerService customerService;

    public CustomerMenu(Scanner scanner) {
        this.scanner = scanner;
        this.customerService = new CustomerService();
    }

    // Main Customer Management Menu
    public void showMenu(Session session) {

        if (session == null) {
            System.out.println("Access denied.");
            return;
        }

        while (true) {

            System.out.println("\n==================================");
            System.out.println("       CUSTOMER MANAGEMENT");
            System.out.println("==================================");

            if (session.hasPermission("CUSTOMER_CREATE")) {
                System.out.println("1. Register New Customer");
            }

            if (session.hasPermission("CUSTOMER_SEARCH")) {
                System.out.println("2. Search Customer by ID");
                System.out.println("3. Search Customer by Name");
                System.out.println("4. Search Customer by Mobile");
                System.out.println("5. View All Customers");
            }

            System.out.println("0. Back to Employee Dashboard");
            System.out.println("----------------------------------");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {

                    case "1":
                        registerCustomer(session);
                        break;

                    case "2":
                        searchById(session);
                        break;

                    case "3":
                        searchByName(session);
                        break;

                    case "4":
                        searchByMobile(session);
                        break;

                    case "5":
                        viewAllCustomers(session);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } catch (SecurityException e) {
                System.out.println("Access denied: " + e.getMessage());

            } catch (IllegalArgumentException e) {
                System.out.println("Validation Error: " + e.getMessage());

            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // 1. Register New Customer
    private void registerCustomer(Session session) throws SQLException {

        System.out.println("\n========== REGISTER CUSTOMER ==========");

        System.out.print("Enter Full Name: ");
        String fullName = scanner.nextLine();

        System.out.print("Enter Date of Birth (YYYY-MM-DD): ");
        String dobInput = scanner.nextLine();

        LocalDate dob = LocalDate.parse(dobInput);

        System.out.print("Enter Mobile Number: ");
        String mobile = scanner.nextLine();

        System.out.print("Enter Address: ");
        String address = scanner.nextLine();

        System.out.println("\nEnter KYC Details in JSON format.");
        System.out.println("Example: {\"documentType\":\"PAN\",\"verified\":false}");
        System.out.print("KYC Details: ");
        String kycDetails = scanner.nextLine();

        Customer customer = new Customer(
                fullName,
                dob,
                mobile,
                address,
                kycDetails
        );

        long customerId =
                customerService.registerCustomer(session, customer);

        System.out.println("\nCustomer registered successfully!");
        System.out.println("Generated Customer ID: " + customerId);
    }

    // 2. Search Customer by ID
    private void searchById(Session session) throws SQLException {

        System.out.print("\nEnter Customer ID: ");

        long customerId = Long.parseLong(scanner.nextLine());

        Customer customer =
                customerService.getCustomerById(session, customerId);

        if (customer == null) {
            System.out.println("Customer not found.");
        } else {
            displayCustomer(customer);
        }
    }

    // 3. Search Customer by Name
    private void searchByName(Session session) throws SQLException {

        System.out.print("\nEnter Customer Name: ");

        String name = scanner.nextLine();

        List<Customer> customers =
                customerService.searchCustomersByName(session, name);

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("\nCustomers Found: " + customers.size());

        for (Customer customer : customers) {
            displayCustomer(customer);
        }
    }

    // 4. Search Customer by Mobile
    private void searchByMobile(Session session) throws SQLException {

        System.out.print("\nEnter Mobile Number: ");

        String mobile = scanner.nextLine();

        Customer customer =
                customerService.getCustomerByMobile(session, mobile);

        if (customer == null) {
            System.out.println("Customer not found.");
        } else {
            displayCustomer(customer);
        }
    }

    // 5. View All Customers
    private void viewAllCustomers(Session session) throws SQLException {

        List<Customer> customers =
                customerService.getAllCustomers(session);

        if (customers.isEmpty()) {
            System.out.println("\nNo customer records available.");
            return;
        }

        System.out.println("\n========== ALL CUSTOMERS ==========");

        for (Customer customer : customers) {
            displayCustomer(customer);
        }

        System.out.println("Total Customers: " + customers.size());
    }

    // Display Customer Information
    private void displayCustomer(Customer customer) {

        System.out.println("\n----------------------------------");
        System.out.println("Customer ID : " + customer.getCustomerId());
        System.out.println("Name        : " + customer.getFullName());
        System.out.println("Date of Birth: " + customer.getDateOfBirth());
        System.out.println("Mobile      : " + customer.getMobile());
        System.out.println("Address     : " + customer.getAddress());
        System.out.println("KYC Details : " + customer.getKycDetails());
        System.out.println("Created At  : " + customer.getCreatedAt());
        System.out.println("----------------------------------");
    }
}
