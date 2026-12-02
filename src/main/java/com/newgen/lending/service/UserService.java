package com.newgen.lending.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.newgen.lending.dao.UserDAO;
import com.newgen.lending.model.AppUser;
import com.newgen.lending.security.PasswordUtil;
import com.newgen.lending.security.Session;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    // Check administrator permission

    private void checkPermission(Session session) {

        if (session == null ||
                !session.isAdmin() ||
                !session.hasPermission("USER_MANAGE")) {

            throw new SecurityException(
                    "Access denied. Admin permission required.");
        }
    }

    // Validate username

    private void validateUsername(String username) {

        if (username == null || username.isBlank()) {

            throw new IllegalArgumentException(
                    "Username is required.");
        }

        if (!username.matches("[a-zA-Z0-9._-]{4,50}")) {

            throw new IllegalArgumentException(
                    "Username must contain 4-50 characters "
                    + "using letters, numbers, dots, hyphens or underscores.");
        }
    }

    // Validate password

    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        if (password.length() > 72) {

            throw new IllegalArgumentException(
                    "Password cannot exceed 72 characters.");
        }
    }

    // Check username availability

    private void checkUsernameAvailable(String username)
            throws SQLException {

        Optional<AppUser> existing =
                userDAO.findByUsername(username);

        if (existing.isPresent()) {

            throw new IllegalArgumentException(
                    "Username already exists.");
        }
    }

    // 1. Create Employee

    public long createEmployee(
            Session session,
            String username,
            String fullName,
            String password,
            String designationCode,
            String branchCode) throws SQLException {

        checkPermission(session);

        validateUsername(username);
        validatePassword(password);

        if (fullName == null || fullName.isBlank()) {

            throw new IllegalArgumentException(
                    "Employee name is required.");
        }

        if (designationCode == null ||
                designationCode.isBlank()) {

            throw new IllegalArgumentException(
                    "Designation is required.");
        }

        if (branchCode == null || branchCode.isBlank()) {

            throw new IllegalArgumentException(
                    "Branch code is required.");
        }

        username = username.trim().toLowerCase();
        fullName = fullName.trim();

        designationCode =
                designationCode.trim().toUpperCase();

        branchCode =
                branchCode.trim().toUpperCase();

        checkUsernameAvailable(username);

        String passwordHash =
                PasswordUtil.hashPassword(password);

        try {

            return userDAO.createEmployee(
                    username,
                    fullName,
                    passwordHash,
                    designationCode,
                    branchCode
            );

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {

                throw new IllegalArgumentException(
                        "Duplicate username or invalid branch/designation.",
                        e
                );
            }

            throw e;
        }
    }

    // 2. Create Customer Login

    public long createCustomerAccount(
            Session session,
            String username,
            String password,
            long customerId) throws SQLException {

        checkPermission(session);

        validateUsername(username);
        validatePassword(password);

        if (customerId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid customer ID.");
        }

        username = username.trim().toLowerCase();

        checkUsernameAvailable(username);

        String passwordHash =
                PasswordUtil.hashPassword(password);

        try {

            return userDAO.createCustomerAccount(
                    username,
                    passwordHash,
                    customerId
            );

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {

                throw new IllegalArgumentException(
                        "Username already exists or customer "
                        + "already has a login account.",
                        e
                );
            }

            throw e;
        }
    }

    // 3. View All Users

    public List<AppUser> getAllUsers(Session session)
            throws SQLException {

        checkPermission(session);

        return userDAO.getAllUsers();
    }

    // 4. Search User

    public Optional<AppUser> searchUser(
            Session session,
            String username) throws SQLException {

        checkPermission(session);

        if (username == null || username.isBlank()) {

            throw new IllegalArgumentException(
                    "Username is required.");
        }

        return userDAO.findByUsername(
                username.trim().toLowerCase());
    }

    // 5 and 6. Activate / Deactivate

    public void changeUserStatus(
            Session session,
            String username,
            boolean active) throws SQLException {

        checkPermission(session);

        if (username == null || username.isBlank()) {

            throw new IllegalArgumentException(
                    "Username is required.");
        }

        username = username.trim().toLowerCase();

        Optional<AppUser> result =
                userDAO.findByUsername(username);

        if (result.isEmpty()) {

            throw new IllegalArgumentException(
                    "User does not exist.");
        }

        AppUser target = result.get();

        if (target.getUserId() == session.getUser().getUserId()) {

            throw new IllegalArgumentException(
                    "You cannot deactivate or change your own account status.");
        }

        if (target.isActive() == active) {

            throw new IllegalArgumentException(
                    active
                    ? "Account is already active."
                    : "Account is already inactive.");
        }

        // Protect the last active administrator

        if (!active && "ADMIN".equals(target.getRole())) {

            int activeAdmins = userDAO.countActiveAdmins();

            if (activeAdmins <= 1) {

                throw new IllegalArgumentException(
                        "Cannot deactivate the last active administrator.");
            }
        }

        boolean updated = userDAO.updateAccountStatus(
                target.getUserId(),
                active
        );

        if (!updated) {

            throw new IllegalStateException(
                    "Account status could not be updated.");
        }
    }

    // 7. Reset Password

    public void resetPassword(
            Session session,
            String username,
            String newPassword) throws SQLException {

        checkPermission(session);

        validatePassword(newPassword);

        Optional<AppUser> result =
                userDAO.findByUsername(username.trim().toLowerCase());

        if (result.isEmpty()) {

            throw new IllegalArgumentException(
                    "User does not exist.");
        }

        String newHash =
                PasswordUtil.hashPassword(newPassword);

        boolean updated = userDAO.updatePassword(
                result.get().getUserId(),
                newHash
        );

        if (!updated) {

            throw new IllegalStateException(
                    "Password reset failed.");
        }
    }
}
