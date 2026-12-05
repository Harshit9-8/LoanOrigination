package com.newgen.lending.service;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Set;

import com.newgen.lending.dao.UserDAO;
import com.newgen.lending.dao.PermissionDAO;
import com.newgen.lending.model.AppUser;
import com.newgen.lending.security.PasswordUtil;
import com.newgen.lending.security.Session;

public class AuthService {

    private final UserDAO userDAO;
    private final PermissionDAO permissionDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
        this.permissionDAO = new PermissionDAO();
    }

    public Optional<Session> login(String username, String password) throws SQLException {
        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {

            return Optional.empty();
        }

        Optional<AppUser> result =
                userDAO.findByUsername(username.trim());

        if (result.isEmpty()) {
            return Optional.empty();
        }

        AppUser user = result.get();

        // Check whether account is active
        if (!user.isActive()) {
            return Optional.empty();
        }

        // Verify BCrypt password
        boolean validPassword =
                PasswordUtil.verifyPassword(
                        password,
                        user.getPasswordHash()
                );

        if (!validPassword) {
            return Optional.empty();
        }

        // Load permissions from database
        Set<String> permissions =
                permissionDAO.getPermissions(
                        user.getRole(),
                        user.getDesignation()
                );

        // Update login timestamp
        userDAO.updateLastLogin(user.getUserId());

        return Optional.of(
                new Session(user, permissions)
        );
    }

	public void changeOwnPassword(Session session, String currentPassword, String newPassword)
	        throws SQLException {
	
	    // Only logged-in customers can use this feature
	    if (session == null || !session.isCustomer()) {
	        throw new SecurityException("Only customers can change their password here.");
	    }
	
	    // Validate input
	    if (currentPassword == null || currentPassword.isEmpty()) {
	        throw new IllegalArgumentException("Current password cannot be empty.");
	    }
	
	    if (newPassword == null || newPassword.length() < 8) {
	        throw new IllegalArgumentException("New password must contain at least 8 characters.");
	    }
	
	    if (newPassword.equals(currentPassword)) {
	        throw new IllegalArgumentException("New password must be different from the current password.");
	    }
	
	    AppUser user = session.getUser();
	
	    // Verify current password
	    if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
	        throw new IllegalArgumentException("Current password is incorrect.");
	    }
	
	    // Hash the new password
	    String newPasswordHash = PasswordUtil.hashPassword(newPassword);
	
	    // Update password in database
	    userDAO.updatePassword(user.getUserId(), newPasswordHash);
	
	    // Update the current session
	    user.setPasswordHash(newPasswordHash);
	}

}
