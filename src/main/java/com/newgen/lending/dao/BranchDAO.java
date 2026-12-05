package com.newgen.lending.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.newgen.lending.config.DBConnection;
import com.newgen.lending.model.Branch;

public class BranchDAO {

    // 1. Add Branch

    public long addBranch(Branch branch) throws SQLException {

        String sql = """
            INSERT INTO BRANCH
            (branch_code, branch_name, address, city)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, branch.getBranchCode());
            ps.setString(2, branch.getBranchName());
            ps.setString(3, branch.getAddress());
            ps.setString(4, branch.getCity());

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Branch insertion failed.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("Branch ID was not generated.");
    }

    // 2. Get All Branches

    public List<Branch> getAllBranches() throws SQLException {

        List<Branch> branches = new ArrayList<>();

        String sql = """
            SELECT *
            FROM BRANCH
            ORDER BY branch_id
            """;

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(sql);

             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                branches.add(mapBranch(rs));
            }
        }

        return branches;
    }

    // 3. Find Branch By Code

    public Optional<Branch> findByCode(String branchCode)
            throws SQLException {

        String sql = """
            SELECT *
            FROM BRANCH
            WHERE branch_code = ?
            """;

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, branchCode);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapBranch(rs));
                }
            }
        }

        return Optional.empty();
    }

    // 4. Update Branch Details

    public boolean updateBranch(Branch branch)
            throws SQLException {

        String sql = """
            UPDATE BRANCH
            SET branch_name = ?,
                address = ?,
                city = ?
            WHERE branch_code = ?
            """;

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, branch.getBranchName());
            ps.setString(2, branch.getAddress());
            ps.setString(3, branch.getCity());
            ps.setString(4, branch.getBranchCode());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Activate / Deactivate Branch

    public boolean updateStatus(
            String branchCode,
            boolean active) throws SQLException {

        String sql = """
            UPDATE BRANCH
            SET is_active = ?
            WHERE branch_code = ?
            """;

        try (Connection con = DBConnection.getConnection();

             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setString(2, branchCode);

            return ps.executeUpdate() > 0;
        }
    }

 // 6. Find Branch By Customer ID

 public Optional<Branch> findByCustomerId(long customerId)
         throws SQLException {

     String sql = """
         SELECT b.*
         FROM BRANCH b
         INNER JOIN CUSTOMER c
             ON c.branch_id = b.branch_id
         WHERE c.customer_id = ?
           AND b.is_active = 1
         """;

     try (Connection con = DBConnection.getConnection();
          PreparedStatement ps = con.prepareStatement(sql)) {

         ps.setLong(1, customerId);

         try (ResultSet rs = ps.executeQuery()) {

             if (rs.next()) {
                 return Optional.of(mapBranch(rs));
             }
         }
     }

     return Optional.empty();
 }

    // Convert ResultSet to Branch Object

    private Branch mapBranch(ResultSet rs)
            throws SQLException {

        Timestamp timestamp = rs.getTimestamp("created_at");

        return new Branch(

            rs.getLong("branch_id"),

            rs.getString("branch_code"),

            rs.getString("branch_name"),

            rs.getString("address"),

            rs.getString("city"),

            rs.getBoolean("is_active"),

            timestamp.toLocalDateTime()
        );
    }
}