package com.newgen.lending.service;

import com.newgen.lending.dao.CustomerDAO;
import com.newgen.lending.model.Customer;
import com.newgen.lending.security.Session;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import com.newgen.lending.dao.UserDAO;
import com.newgen.lending.config.DBConnection;
import com.newgen.lending.security.PasswordUtil;

import java.sql.Connection;
public class CustomerService {

	private final CustomerDAO customerDAO;
	private final UserDAO userDAO;

	private static final String DEFAULT_CUSTOMER_PASSWORD = "Harshit@123";

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
        this.userDAO = new UserDAO();
    }

    // 1. Get and validate the logged-in employee's branch
    private long getEmployeeBranchId(Session session) {

        if (session == null || !session.isEmployee()) {
            throw new SecurityException(
                    "Only employees can access this module.");
        }

        Long branchId = session.getUser().getBranchId();

        if (branchId == null || branchId <= 0) {
            throw new SecurityException(
                    "Your account is not assigned to a branch.");
        }

        return branchId;
    }

    // 2. Check employee permission
    private void checkPermission(Session session, String permission) {

        getEmployeeBranchId(session);

        if (!session.hasPermission(permission)) {
            throw new SecurityException(
                    "Access denied. Required permission: " + permission);
        }
    }

    // 3. Register a new customer
 // Register customer and automatically create login account
    public long registerCustomer(
            Session session,
            Customer customer,
            String username) throws SQLException {

        // Check employee permission
        checkPermission(session, "CUSTOMER_CREATE");

        // Get branch from logged-in employee
        long branchId = getEmployeeBranchId(session);

        // Validate customer details
        validateCustomer(customer);

        // Validate username
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Username cannot be empty.");
        }

        username = username.trim();

        if (username.length() < 4 || username.length() > 50
                || !username.matches("[a-zA-Z0-9_.@-]+")) {
            throw new IllegalArgumentException(
                    "Username must be 4-50 characters and contain only "
                    + "letters, numbers, dots, underscores, @ or hyphens.");
        }

        // Check duplicate mobile
        if (customerDAO.mobileExists(customer.getMobile())) {
            throw new IllegalArgumentException(
                    "A customer with this mobile number already exists.");
        }

        // Check duplicate username
        if (userDAO.usernameExists(username)) {
            throw new IllegalArgumentException(
                    "This username is already taken. Please choose another.");
        }

        // Assign branch from authenticated employee
        customer.setBranchId(branchId);

        // Generate BCrypt hash for default password
        String passwordHash =
                PasswordUtil.hashPassword(DEFAULT_CUSTOMER_PASSWORD);

        // Both inserts must succeed together
        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // 1. Insert customer record
                long customerId = customerDAO.addCustomer(con, customer);

                // 2. Create customer login account
                userDAO.createCustomerAccount(
                        con,
                        username,
                        passwordHash,
                        customerId
                );

                // Save both records
                con.commit();

                return customerId;

            } catch (SQLException | RuntimeException e) {

                // Undo both inserts if anything fails
                con.rollback();

                throw e;
            }
        }
    }
    // 4. Search customer by ID within employee's branch
    public Customer getCustomerById(Session session, long customerId)
            throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        long branchId = getEmployeeBranchId(session);

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be greater than zero.");
        }

        return customerDAO.findById(customerId, branchId);
    }

    // 5. Search customer by mobile within employee's branch
    public Customer getCustomerByMobile(Session session, String mobile)
            throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        long branchId = getEmployeeBranchId(session);

        validateMobile(mobile);

        return customerDAO.findByMobile(mobile.trim(), branchId);
    }

    // 6. Search customers by name within employee's branch
    public List<Customer> searchCustomersByName(
            Session session, String name) throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        long branchId = getEmployeeBranchId(session);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer name cannot be empty.");
        }

        return customerDAO.searchByName(name.trim(), branchId);
    }

    // 7. View all customers belonging to employee's branch
    public List<Customer> getAllCustomers(Session session)
            throws SQLException {

        checkPermission(session, "CUSTOMER_SEARCH");

        long branchId = getEmployeeBranchId(session);

        return customerDAO.getAllCustomers(branchId);
    }

    // 8. Update customer profile
    public boolean updateCustomerProfile(
            Session session, Customer customer) throws SQLException {

        checkPermission(session, "CUSTOMER_UPDATE");

        long branchId = getEmployeeBranchId(session);

        if (customer == null || customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer information.");
        }

        validateProfile(customer);

        // Check whether customer exists in employee's branch
        Customer existingCustomer =
                customerDAO.findById(customer.getCustomerId(), branchId);

        if (existingCustomer == null) {
            throw new IllegalArgumentException(
                    "Customer not found in your branch.");
        }

        // Check duplicate mobile number
        if (customerDAO.mobileExistsForOtherCustomer(
                customer.getMobile(), customer.getCustomerId())) {

            throw new IllegalArgumentException(
                    "This mobile number is already registered.");
        }

        return customerDAO.updateCustomerProfile(customer, branchId);
    }

    // 9. Update customer KYC details
    public boolean updateCustomerKyc(
            Session session,
            long customerId,
            String kycDetails) throws SQLException {

        checkPermission(session, "KYC_UPDATE");

        long branchId = getEmployeeBranchId(session);

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        if (kycDetails == null || kycDetails.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "KYC details cannot be empty.");
        }

        // Check customer belongs to employee's branch
        Customer existingCustomer =
                customerDAO.findById(customerId, branchId);

        if (existingCustomer == null) {
            throw new IllegalArgumentException(
                    "Customer not found in your branch.");
        }

        return customerDAO.updateCustomerKyc(
                customerId,
                kycDetails.trim(),
                branchId
        );
    }

 // View the logged-in customer's own profile
 public Customer getOwnProfile(Session session) throws SQLException {

     if (session == null || !session.isCustomer()) {
         throw new SecurityException(
                 "Only customers can access their own profile."
         );
     }

     Long customerId = session.getUser().getCustomerId();

     if (customerId == null || customerId <= 0) {
         throw new SecurityException(
                 "Customer account is not linked to a customer record."
         );
     }

     Customer customer = customerDAO.findByCustomerId(customerId);

     if (customer == null) {
         throw new IllegalArgumentException(
                 "Customer profile not found."
         );
     }

     return customer;
 }

    // Validate profile information
    private void validateProfile(Customer customer) {

        if (customer.getFullName() == null
                || customer.getFullName().trim().length() < 2
                || customer.getFullName().trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Name must contain 2 to 100 characters.");
        }

        customer.setFullName(customer.getFullName().trim());

        if (customer.getDateOfBirth() == null
                || customer.getDateOfBirth().isAfter(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Please enter a valid date of birth.");
        }

        validateMobile(customer.getMobile());

        customer.setMobile(customer.getMobile().trim());

        if (customer.getAddress() == null
                || customer.getAddress().trim().isEmpty()
                || customer.getAddress().trim().length() > 255) {

            throw new IllegalArgumentException(
                    "Address cannot be empty and must not exceed 255 characters.");
        }

        customer.setAddress(customer.getAddress().trim());
    }

    // 8. Validate customer information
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

        // Validate mobile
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

    // 9. Validate mobile number
    private void validateMobile(String mobile) {

        if (mobile == null
                || !mobile.trim().matches("[0-9]{10}")) {

            throw new IllegalArgumentException(
                    "Mobile number must contain exactly 10 digits.");
        }
    }
}