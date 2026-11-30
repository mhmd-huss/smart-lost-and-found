
package com.smartlostfound.service;

import java.sql.SQLException;
import java.util.Optional;

import com.smartlostfound.dao.UserDAO;
import com.smartlostfound.model.User;
import com.smartlostfound.security.PasswordUtil;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    // =========================================
    // GET USER PROFILE
    // =========================================

    public Optional<User> getProfile(User currentUser)
            throws SQLException {

        User user = validateAndLoadUser(currentUser);

        // Never expose the password hash
        user.setPasswordHash(null);

        return Optional.of(user);
    }

    // =========================================
    // UPDATE PROFILE
    // =========================================

    public User updateProfile(
            User currentUser,
            String fullName,
            String email) throws SQLException {

        // Retrieve and verify the authenticated user
        User user = validateAndLoadUser(currentUser);

        // Validate full name
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name cannot be empty."
            );
        }

        fullName = fullName.trim();

        if (fullName.length() < 3 || fullName.length() > 150) {
            throw new IllegalArgumentException(
                    "Full name must contain between 3 and 150 characters."
            );
        }

        // Validate email
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email cannot be empty."
            );
        }

        email = email.trim().toLowerCase();

        if (email.length() > 150 ||
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        // Check whether another user already uses this email
        Optional<User> existingEmail = userDAO.findByEmail(email);

        if (existingEmail.isPresent()
                && existingEmail.get().getId() != user.getId()) {

            throw new IllegalArgumentException(
                    "This email is already registered."
            );
        }

        // Update allowed fields only
        user.setFullName(fullName);
        user.setEmail(email);

        // Preserve username, password hash, role and account status
        boolean updated = userDAO.update(user);

        if (!updated) {
            throw new SQLException(
                    "Could not update user profile."
            );
        }

        // Hide password hash before returning
        user.setPasswordHash(null);

        return user;
    }

    // =========================================
    // CHANGE PASSWORD
    // =========================================

    public boolean changePassword(
            User currentUser,
            String currentPassword,
            String newPassword,
            String confirmPassword) throws SQLException {

        // Retrieve and verify the authenticated user
        User user = validateAndLoadUser(currentUser);

        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter your current password."
            );
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "New password must contain at least 8 characters."
            );
        }

        if (confirmPassword == null ||
                !newPassword.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "New passwords do not match."
            );
        }

        // Verify current password
        if (!PasswordUtil.verifyPassword(
                currentPassword,
                user.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect."
            );
        }

        // Prevent reusing the current password
        if (PasswordUtil.verifyPassword(
                newPassword,
                user.getPasswordHash())) {

            throw new IllegalArgumentException(
                    "New password must be different from the current password."
            );
        }

        // Hash the new password
        String newHash = PasswordUtil.hashPassword(newPassword);

        user.setPasswordHash(newHash);

        return userDAO.update(user);
    }

    // =========================================
    // VALIDATE AND LOAD AUTHENTICATED USER
    // =========================================

    private User validateAndLoadUser(User currentUser)
            throws SQLException {

        if (currentUser == null || currentUser.getId() <= 0) {
            throw new SecurityException(
                    "A valid authenticated user is required."
            );
        }

        // Retrieve the latest user information from MySQL
        User databaseUser = userDAO.findById(currentUser.getId())
                .orElseThrow(() -> new SecurityException(
                        "User account does not exist."
                ));

        // Check account status
        if (!databaseUser.isActive()) {
            throw new SecurityException(
                    "Your account has been deactivated."
            );
        }

        // Detect role changes
        if (databaseUser.getRole() != currentUser.getRole()) {
            throw new SecurityException(
                    "Your account permissions have changed. Please log in again."
            );
        }

        return databaseUser;
    }
}
