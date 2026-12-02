package com.newgen.lending.service;

import com.newgen.lending.dao.CustomerDAO;
import com.newgen.lending.model.Customer;
import com.newgen.lending.security.Session;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    // 1. Check whether the employee has the required permission
    private void checkPermission(Session session, String permission) {

        if (session == null || !session.hasPermission(permission)) {
            throw new SecurityException(
                    "Access denied. Required permission: " + permission);
        }
    }

    // 2. Register a new customer
    public long registerCustomer(Session session, Customer customer)
            throws SQLException {

        checkPermission(session, "CUSTOMER_CREATE");

        validateCustomer(customer);

        // Check duplicate mobile number
        Customer existing =
                customerDAO.findByMobile(customer.getMobile());

        if (existing != null) {
            throw new IllegalArgumentException(
                    "A customer with this mobile number already exists.");
        }

        return customerDAO.addCustomer(customer);
    }

    // 3. Search customer by ID
    public Customer getCustomerById(Session session, long customerId)
            throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be greater than zero.");
        }

        return customerDAO.findById(customerId);
    }

    // 4. Search customer by mobile number
    public Customer getCustomerByMobile(Session session, String mobile)
            throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        validateMobile(mobile);

        return customerDAO.findByMobile(mobile);
    }

    // 5. Search customers by name
    public List<Customer> searchCustomersByName(
            Session session, String name) throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer name cannot be empty.");
        }

        return customerDAO.searchByName(name.trim());
    }

    // 6. View all customers
    public List<Customer> getAllCustomers(Session session)
            throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        return customerDAO.getAllCustomers();
    }

    // 7. Validate customer information
    private void validateCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer details cannot be null.");
        }

        // Validate name
        if (customer.getFullName() == null
                || customer.getFullName().trim().length() < 2
                || customer.getFullName().trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Customer name must contain 2 to 100 characters.");
        }

        customer.setFullName(customer.getFullName().trim());

        // Validate date of birth
        LocalDate dob = customer.getDateOfBirth();

        if (dob == null || dob.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Please enter a valid date of birth.");
        }

        // Validate mobile number
        validateMobile(customer.getMobile());

        customer.setMobile(customer.getMobile().trim());

        // Validate address
        if (customer.getAddress() == null
                || customer.getAddress().trim().isEmpty()
                || customer.getAddress().trim().length() > 255) {

            throw new IllegalArgumentException(
                    "Address cannot be empty and must not exceed 255 characters.");
        }

        customer.setAddress(customer.getAddress().trim());

        // Validate KYC details
        if (customer.getKycDetails() == null
                || customer.getKycDetails().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "KYC details cannot be empty.");
        }

        customer.setKycDetails(customer.getKycDetails().trim());
    }

    // 8. Validate mobile number
    private void validateMobile(String mobile) {

        if (mobile == null
                || !mobile.trim().matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "Mobile number must contain exactly 10 digits.");
        }
    }
}
