package com.newgen.lending.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.newgen.lending.dao.BranchDAO;
import com.newgen.lending.model.Branch;
import com.newgen.lending.security.Session;

public class BranchService {

    private final BranchDAO branchDAO;

    public BranchService() {
        this.branchDAO = new BranchDAO();
    }

    // Check administrator permission

    private void checkPermission(Session session) {

        if (session == null ||
                !session.isAdmin() ||
                !session.hasPermission("BRANCH_MANAGE")) {

            throw new SecurityException(
                    "Access denied. Admin permission required.");
        }
    }

    // 1. Add Branch

    public long addBranch(
            Session session,
            Branch branch) throws SQLException {

        checkPermission(session);

        validateBranch(branch);

        Optional<Branch> existing =
                branchDAO.findByCode(branch.getBranchCode());

        if (existing.isPresent()) {

            throw new IllegalArgumentException(
                    "Branch code already exists.");
        }

        try {

            return branchDAO.addBranch(branch);

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {

                throw new IllegalArgumentException(
                        "Branch code already exists.", e);
            }

            throw e;
        }
    }

    // 2. Get All Branches

    public List<Branch> getAllBranches(Session session)
            throws SQLException {

        checkPermission(session);

        return branchDAO.getAllBranches();
    }

    // 3. Search Branch By Code

    public Optional<Branch> findByCode(
            Session session,
            String branchCode) throws SQLException {

        checkPermission(session);

        if (branchCode == null || branchCode.isBlank()) {

            throw new IllegalArgumentException(
                    "Branch code is required.");
        }

        return branchDAO.findByCode(
                branchCode.trim().toUpperCase());
    }

    // 4. Update Branch

    public boolean updateBranch(
            Session session,
            Branch branch) throws SQLException {

        checkPermission(session);

        if (branch == null) {
            throw new IllegalArgumentException(
                    "Branch details are required.");
        }

        validateBranch(branch);

        Optional<Branch> existing =
                branchDAO.findByCode(branch.getBranchCode());

        if (existing.isEmpty()) {

            throw new IllegalArgumentException(
                    "Branch does not exist.");
        }

        if (!existing.get().isActive()) {

            throw new IllegalArgumentException(
                    "Inactive branch cannot be updated.");
        }

        return branchDAO.updateBranch(branch);
    }

    // 5. Activate / Deactivate Branch

    public boolean changeBranchStatus(
            Session session,
            String branchCode,
            boolean active) throws SQLException {

        checkPermission(session);

        if (branchCode == null || branchCode.isBlank()) {

            throw new IllegalArgumentException(
                    "Branch code is required.");
        }

        String code = branchCode.trim().toUpperCase();

        Optional<Branch> existing =
                branchDAO.findByCode(code);

        if (existing.isEmpty()) {

            throw new IllegalArgumentException(
                    "Branch does not exist.");
        }

        if (existing.get().isActive() == active) {

            throw new IllegalArgumentException(
                    active
                    ? "Branch is already active."
                    : "Branch is already inactive.");
        }

        return branchDAO.updateStatus(code, active);
    }

    // Validation

    private void validateBranch(Branch branch) {

        if (branch == null) {

            throw new IllegalArgumentException(
                    "Branch details cannot be empty.");
        }

        String code = branch.getBranchCode();

        if (code == null || code.isBlank()) {

            throw new IllegalArgumentException(
                    "Branch code is required.");
        }

        code = code.trim().toUpperCase();

        if (!code.matches("[A-Z0-9_-]{2,20}")) {

            throw new IllegalArgumentException(
                    "Branch code must contain 2-20 letters, "
                    + "numbers, hyphens or underscores.");
        }

        if (branch.getBranchName() == null ||
                branch.getBranchName().isBlank()) {

            throw new IllegalArgumentException(
                    "Branch name is required.");
        }

        if (branch.getBranchName().trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Branch name cannot exceed 100 characters.");
        }

        if (branch.getCity() == null ||
                branch.getCity().isBlank()) {

            throw new IllegalArgumentException(
                    "City is required.");
        }

        if (branch.getAddress() != null &&
                branch.getAddress().length() > 255) {

            throw new IllegalArgumentException(
                    "Address cannot exceed 255 characters.");
        }

        // Normalize branch code
        // Branch model can be updated using its setter.
        branch.setBranchCode(code);
    }
}
