
package com.newgen.lending.security;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private static final int WORK_FACTOR = 12;

    private PasswordUtil() {
        // Prevent object creation
    }

    // Generate BCrypt hash
    public static String hashPassword(String plainPassword) {

        if (plainPassword == null || plainPassword.length() < 8) {
            throw new IllegalArgumentException(
                "Password must contain at least 8 characters."
            );
        }

        return BCrypt.hashpw(
            plainPassword,
            BCrypt.gensalt(WORK_FACTOR)
        );
    }

    // Verify entered password
    public static boolean verifyPassword(
            String plainPassword,
            String hashedPassword) {

        if (plainPassword == null || hashedPassword == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(
                plainPassword,
                hashedPassword
            );
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
