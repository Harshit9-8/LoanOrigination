package com.newgen.lending.dao;
import com.newgen.lending.config.DBConnection;
import com.newgen.lending.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // 1. Register customer with branch ID

	// Register customer using a new database connection
	public long addCustomer(Customer customer) throws SQLException {

	    try (Connection con = DBConnection.getConnection()) {
	        return addCustomer(con, customer);
	    }
	}

	// Register customer using an existing database connection
	public long addCustomer(Connection con, Customer customer)
	        throws SQLException {

	    String sql = """
	            INSERT INTO CUSTOMER
	            (branch_id, name, date_of_birth, mobile,
	             address, kyc_details)
	            VALUES (?, ?, ?, ?, ?, ?)
	            """;

	    try (PreparedStatement ps = con.prepareStatement(
	            sql, Statement.RETURN_GENERATED_KEYS)) {

	        ps.setLong(1, customer.getBranchId());
	        ps.setString(2, customer.getFullName());
	        ps.setDate(3, java.sql.Date.valueOf(
	                customer.getDateOfBirth()));
	        ps.setString(4, customer.getMobile());
	        ps.setString(5, customer.getAddress());
	        ps.setString(6, customer.getKycDetails());

	        int rows = ps.executeUpdate();

	        if (rows == 0) {
	            throw new SQLException("Customer registration failed.");
	        }

	        try (ResultSet rs = ps.getGeneratedKeys()) {
	            if (rs.next()) {
	                return rs.getLong(1);
	            }
	        }
	    }

	    throw new SQLException("Customer ID was not generated.");
	}


    // 2. Find customer by ID within branch
    public Customer findById(long customerId, long branchId)
            throws SQLException {

        String sql = """
                SELECT * FROM CUSTOMER
                WHERE customer_id = ? AND branch_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, customerId);
            ps.setLong(2, branchId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        }

        return null;
    }

    // 3. Find customer by mobile within branch
    public Customer findByMobile(String mobile, long branchId)
            throws SQLException {

        String sql = """
                SELECT * FROM CUSTOMER
                WHERE mobile = ? AND branch_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mobile);
            ps.setLong(2, branchId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        }

        return null;
    }

    // 4. Check duplicate mobile globally
    public boolean mobileExists(String mobile) throws SQLException {

        String sql = """
                SELECT customer_id FROM CUSTOMER
                WHERE mobile = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mobile);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 5. Search customer by name within branch
    public List<Customer> searchByName(String name, long branchId)
            throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT * FROM CUSTOMER
                WHERE name LIKE ? AND branch_id = ?
                ORDER BY customer_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");
            ps.setLong(2, branchId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapCustomer(rs));
                }
            }
        }

        return customers;
    }

    // 6. Retrieve all customers within branch
    public List<Customer> getAllCustomers(long branchId)
            throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT * FROM CUSTOMER
                WHERE branch_id = ?
                ORDER BY customer_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, branchId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapCustomer(rs));
                }
            }
        }

        return customers;
    }

    // 8. Update customer profile within employee's branch
    public boolean updateCustomerProfile(Customer customer, long branchId)
            throws SQLException {

        String sql = """
                UPDATE CUSTOMER
                SET name = ?,
                    date_of_birth = ?,
                    mobile = ?,
                    address = ?
                WHERE customer_id = ?
                  AND branch_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customer.getFullName());

            ps.setDate(
                2,
                java.sql.Date.valueOf(customer.getDateOfBirth())
            );

            ps.setString(3, customer.getMobile());
            ps.setString(4, customer.getAddress());
            ps.setLong(5, customer.getCustomerId());
            ps.setLong(6, branchId);

            return ps.executeUpdate() > 0;
        }
    }

    // 9. Update customer KYC within employee's branch
    public boolean updateCustomerKyc(
            long customerId,
            String kycDetails,
            long branchId) throws SQLException {

        String sql = """
                UPDATE CUSTOMER
                SET kyc_details = ?
                WHERE customer_id = ?
                  AND branch_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, kycDetails);
            ps.setLong(2, customerId);
            ps.setLong(3, branchId);

            return ps.executeUpdate() > 0;
        }
    }

    // Check whether mobile belongs to another customer
    public boolean mobileExistsForOtherCustomer(
            String mobile, long customerId) throws SQLException {

        String sql = """
                SELECT customer_id
                FROM CUSTOMER
                WHERE mobile = ?
                  AND customer_id != ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mobile);
            ps.setLong(2, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // 10. Find customer by their own customer ID
    public Customer findByCustomerId(long customerId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM CUSTOMER
                WHERE customer_id = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        }

        return null;
    }

    // 7. Convert ResultSet into Customer object
    private Customer mapCustomer(ResultSet rs) throws SQLException {

        Customer customer = new Customer();

        customer.setCustomerId(rs.getLong("customer_id"));

        long branchId = rs.getLong("branch_id");

        if (!rs.wasNull()) {
            customer.setBranchId(branchId);
        }

        customer.setFullName(rs.getString("name"));

        java.sql.Date dob = rs.getDate("date_of_birth");

        if (dob != null) {
            customer.setDateOfBirth(dob.toLocalDate());
        }

        customer.setMobile(rs.getString("mobile"));
        customer.setAddress(rs.getString("address"));
        customer.setKycDetails(rs.getString("kyc_details"));

        java.sql.Timestamp createdAt =
                rs.getTimestamp("created_at");

        if (createdAt != null) {
            customer.setCreatedAt(createdAt.toLocalDateTime());
        }

        return customer;
    }
}