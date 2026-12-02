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

    // 1. Register a new customer
    public long addCustomer(Customer customer) throws SQLException {

        String sql = """
                INSERT INTO CUSTOMER
                (name, date_of_birth, mobile, address, kyc_details)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, customer.getFullName());
            ps.setDate(2, java.sql.Date.valueOf(
                    customer.getDateOfBirth()));
            ps.setString(3, customer.getMobile());
            ps.setString(4, customer.getAddress());
            ps.setString(5, customer.getKycDetails());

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

    // 2. Find customer by ID
    public Customer findById(long customerId) throws SQLException {

        String sql = "SELECT * FROM CUSTOMER WHERE customer_id = ?";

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

    // 3. Find customer by mobile number
    public Customer findByMobile(String mobile) throws SQLException {

        String sql = "SELECT * FROM CUSTOMER WHERE mobile = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, mobile);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        }

        return null;
    }

    // 4. Search customers by name
    public List<Customer> searchByName(String name) throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT * FROM CUSTOMER
                WHERE name LIKE ?
                ORDER BY customer_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + name + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    customers.add(mapCustomer(rs));
                }
            }
        }

        return customers;
    }

    // 5. Retrieve all customers
    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT * FROM CUSTOMER
                ORDER BY customer_id
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                customers.add(mapCustomer(rs));
            }
        }

        return customers;
    }

    // 6. Convert ResultSet into Customer object
    private Customer mapCustomer(ResultSet rs) throws SQLException {

        Customer customer = new Customer();

        customer.setCustomerId(rs.getLong("customer_id"));
        customer.setFullName(rs.getString("name"));

        java.sql.Date dob = rs.getDate("date_of_birth");

        if (dob != null) {
            customer.setDateOfBirth(dob.toLocalDate());
        }

        customer.setMobile(rs.getString("mobile"));
        customer.setAddress(rs.getString("address"));
        customer.setKycDetails(rs.getString("kyc_details"));

        java.sql.Timestamp createdAt = rs.getTimestamp("created_at");

        if (createdAt != null) {
            customer.setCreatedAt(createdAt.toLocalDateTime());
        }

        return customer;
    }
}
