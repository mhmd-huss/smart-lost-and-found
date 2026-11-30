
package com.smartlostfound.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

import com.smartlostfound.dao.UserDAO;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.UserRole;
import com.smartlostfound.security.PasswordUtil;

public class AuthenticationService {

    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    // =========================================
    // REGISTER
    // =========================================

    public User register(
            String fullName,
            String username,
            String email,
            String password,
            String confirmPassword) throws SQLException {

        // Validate inputs
        validateRegistration(
                fullName,
                username,
                email,
                password,
                confirmPassword
        );

        // Normalize text fields
        fullName = fullName.trim();
        username = username.trim();
        email = email.trim().toLowerCase();

        // Check duplicate username
        if (userDAO.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username is already taken."
            );
        }

        // Check duplicate email
        if (userDAO.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        // Hash password
        String passwordHash = PasswordUtil.hashPassword(password);

        // Create user
        User user = new User(
                0,
                fullName,
                username,
                email,
                passwordHash,
                UserRole.USER,
                LocalDateTime.now(),
                true
        );

        // Save user
        userDAO.insert(user);

        // Never expose the stored hash to the UI
        user.setPasswordHash(null);

        return user;
    }

    // =========================================
    // LOGIN
    // =========================================

    public Optional<User> login(
            String usernameOrEmail,
            String password) throws SQLException {

        if (usernameOrEmail == null ||
                usernameOrEmail.isBlank()) {

            throw new IllegalArgumentException(
                    "Please enter your username or email."
            );
        }

        if (password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please enter your password."
            );
        }

        String identifier = usernameOrEmail.trim();

        Optional<User> result;

        if (identifier.contains("@")) {

            result = userDAO.findByEmail(
                    identifier.toLowerCase()
            );

        } else {

            result = userDAO.findByUsername(identifier);
        }

        if (result.isEmpty()) {
            return Optional.empty();
        }

        User user = result.get();

        // Check whether account is active
        if (!user.isActive()) {
            return Optional.empty();
        }

        // Verify password
        String passwordHash = user.getPasswordHash();

        if (passwordHash == null || passwordHash.isBlank()) {
            return Optional.empty();
        }

        boolean validPassword = PasswordUtil.verifyPassword(
                password,
                passwordHash
        );

        if (!validPassword) {
            return Optional.empty();
        }

        // Don't expose password hash to the UI
        user.setPasswordHash(null);

        return Optional.of(user);
    }

    // =========================================
    // REGISTRATION VALIDATION
    // =========================================

    private void validateRegistration(
            String fullName,
            String username,
            String email,
            String password,
            String confirmPassword) {

        if (isEmpty(fullName) ||
                isEmpty(username) ||
                isEmpty(email) ||
                isEmpty(password) ||
                isEmpty(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Please fill in all fields."
            );
        }

        if (fullName.trim().length() < 3 ||
                fullName.trim().length() > 150) {

            throw new IllegalArgumentException(
                    "Full name must contain between 3 and 150 characters."
            );
        }

        if (!username.trim().matches("[A-Za-z0-9_]{3,30}")) {

            throw new IllegalArgumentException(
                    "Username must contain 3-30 letters, numbers, or underscores."
            );
        }

        if (username.equalsIgnoreCase("admin")) {

            throw new IllegalArgumentException(
                    "This username is reserved."
            );
        }

        email = email.trim();

        if (email.length() > 150 ||
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (password.length() < 8) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (!password.equals(confirmPassword)) {

            throw new IllegalArgumentException(
                    "Passwords do not match."
            );
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}
