package com.newgen.lending.dao;

import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import com.newgen.lending.config.DBConnection;
import com.newgen.lending.model.AppUser;

public class UserDAO {

    public Optional<AppUser> findByUsername(String username)
            throws SQLException {

        String sql = """
            SELECT
                u.user_id,
                u.username,
                u.full_name,
                u.password_hash,
                u.is_active,
                u.branch_id,
                u.customer_id,
                r.role_name,
                d.designation_code

            FROM APP_USER u

            JOIN ROLE r
                ON u.role_id = r.role_id

            LEFT JOIN DESIGNATION d
                ON u.designation_id = d.designation_id

            WHERE u.username = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

            	if (rs.next()) {
                    return Optional.of(mapUser(rs));
                }

            }
        }

        return Optional.empty();
    }
    public void updateLastLogin(long userId) throws SQLException {
        String sql = """
            UPDATE APP_USER
            SET last_login_at = CURRENT_TIMESTAMP,
                failed_login_attempts = 0,
                locked_until = NULL
            WHERE user_id = ?
            """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

	public long createEmployee(
	        String username,
	        String fullName,
	        String passwordHash,
	        String designationCode,
	        String branchCode) throws SQLException {
	
	    String sql = """
	        INSERT INTO APP_USER
	        (
	            username,
	            full_name,
	            password_hash,
	            role_id,
	            designation_id,
	            branch_id
	        )
	
	        SELECT
	            ?, ?, ?,
	            r.role_id,
	            d.designation_id,
	            b.branch_id
	
	        FROM ROLE r
	
	        JOIN DESIGNATION d
	            ON d.designation_code = ?
	
	        JOIN BRANCH b
	            ON b.branch_code = ?
	            AND b.is_active = TRUE
	
	        WHERE r.role_name = 'EMPLOYEE'
	        """;
	
	    try (Connection con = DBConnection.getConnection();
	
	         PreparedStatement ps = con.prepareStatement(
	                 sql, Statement.RETURN_GENERATED_KEYS)) {
	
	        ps.setString(1, username);
	        ps.setString(2, fullName);
	        ps.setString(3, passwordHash);
	        ps.setString(4, designationCode);
	        ps.setString(5, branchCode);
	
	        int rows = ps.executeUpdate();
	
	        if (rows == 0) {
	            throw new SQLException(
	                    "Invalid designation or inactive/non-existing branch.");
	        }
	
	        try (ResultSet rs = ps.getGeneratedKeys()) {
	
	            if (rs.next()) {
	                return rs.getLong(1);
	            }
	        }
	    }
	
	    throw new SQLException("User ID could not be generated.");
	}
	// Creates customer account using a new database connection
	public long createCustomerAccount(
	        String username,
	        String passwordHash,
	        long customerId) throws SQLException {

	    try (Connection con = DBConnection.getConnection()) {
	        return createCustomerAccount(
	                con, username, passwordHash, customerId);
	    }
	}


	// Creates customer account using an existing database connection
	public long createCustomerAccount(
	        Connection con,
	        String username,
	        String passwordHash,
	        long customerId) throws SQLException {

	    String sql = """
	            INSERT INTO APP_USER
	            (username, full_name, password_hash, role_id, customer_id)
	            SELECT ?, c.name, ?, r.role_id, c.customer_id
	            FROM CUSTOMER c
	            JOIN ROLE r ON r.role_name = 'CUSTOMER'
	            WHERE c.customer_id = ?
	            """;

	    try (PreparedStatement ps = con.prepareStatement(
	            sql, Statement.RETURN_GENERATED_KEYS)) {

	        ps.setString(1, username);
	        ps.setString(2, passwordHash);
	        ps.setLong(3, customerId);

	        int rows = ps.executeUpdate();

	        if (rows == 0) {
	            throw new SQLException(
	                    "Customer login account could not be created. "
	                    + "Check whether the CUSTOMER role exists.");
	        }

	        try (ResultSet rs = ps.getGeneratedKeys()) {
	            if (rs.next()) {
	                return rs.getLong(1);
	            }
	        }
	    }

	    throw new SQLException("Customer user ID was not generated.");
	}
	// Check whether username already exists
	public boolean usernameExists(String username) throws SQLException {

	    String sql = "SELECT 1 FROM APP_USER WHERE username = ?";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {

	        ps.setString(1, username);

	        try (ResultSet rs = ps.executeQuery()) {
	            return rs.next();
	        }
	    }
	}
	
	public List<AppUser> getAllUsers() throws SQLException {
	
	    List<AppUser> users = new ArrayList<>();
	
	    String sql = """
	        SELECT
	            u.user_id,
	            u.username,
	            u.full_name,
	            u.password_hash,
	            u.is_active,
	            u.branch_id,
	            u.customer_id,
	            r.role_name,
	            d.designation_code
	
	        FROM APP_USER u
	
	        JOIN ROLE r
	            ON u.role_id = r.role_id
	
	        LEFT JOIN DESIGNATION d
	            ON u.designation_id = d.designation_id
	
	        ORDER BY u.user_id
	        """;
	
	    try (Connection con = DBConnection.getConnection();
	
	         PreparedStatement ps = con.prepareStatement(sql);
	
	         ResultSet rs = ps.executeQuery()) {
	
	        while (rs.next()) {
	
	            users.add(mapUser(rs));
	        }
	    }
	
	    return users;
	}
	public boolean updateAccountStatus(
	        long userId,
	        boolean active) throws SQLException {
	
	    String sql = """
	        UPDATE APP_USER
	        SET is_active = ?
	        WHERE user_id = ?
	        """;
	
	    try (Connection con = DBConnection.getConnection();
	
	         PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setBoolean(1, active);
	        ps.setLong(2, userId);
	
	        return ps.executeUpdate() > 0;
	    }
	}
	public boolean updatePassword(
	        long userId,
	        String passwordHash) throws SQLException {
	
	    String sql = """
	        UPDATE APP_USER
	
	        SET password_hash = ?,
	            failed_login_attempts = 0,
	            locked_until = NULL
	
	        WHERE user_id = ?
	        """;
	
	    try (Connection con = DBConnection.getConnection();
	
	         PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setString(1, passwordHash);
	        ps.setLong(2, userId);
	
	        return ps.executeUpdate() > 0;
	    }
	}
	public int countActiveAdmins() throws SQLException {
	
	    String sql = """
	        SELECT COUNT(*)
	
	        FROM APP_USER u
	
	        JOIN ROLE r
	            ON u.role_id = r.role_id
	
	        WHERE r.role_name = 'ADMIN'
	          AND u.is_active = TRUE
	        """;
	
	    try (Connection con = DBConnection.getConnection();
	
	         PreparedStatement ps = con.prepareStatement(sql);
	
	         ResultSet rs = ps.executeQuery()) {
	
	        rs.next();
	
	        return rs.getInt(1);
	    }
	}
	private AppUser mapUser(ResultSet rs) throws SQLException {
	
	    Long branchId =
	            rs.getObject("branch_id", Long.class);
	
	    Long customerId =
	            rs.getObject("customer_id", Long.class);
	
	    return new AppUser(
	
	            rs.getLong("user_id"),
	
	            rs.getString("username"),
	
	            rs.getString("full_name"),
	
	            rs.getString("password_hash"),
	
	            rs.getString("role_name"),
	
	            rs.getString("designation_code"),
	
	            branchId,
	
	            customerId,
	
	            rs.getBoolean("is_active")
	    );
	}
}