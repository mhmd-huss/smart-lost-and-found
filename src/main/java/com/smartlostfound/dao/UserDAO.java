
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.UserRole;

public class UserDAO {

    // =========================================
    // INSERT USER
    // =========================================

    public int insert(User user) throws SQLException {

        String sql = """
                INSERT INTO users
                (full_name, username, email, password_hash, role, is_active)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPasswordHash());
            statement.setString(5, user.getRole().name());
            statement.setBoolean(6, user.isActive());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    user.setId(generatedId);
                    return generatedId;
                }
            }
        }

        throw new SQLException("Creating user failed. No ID returned.");
    }

    // =========================================
    // FIND USER BY ID
    // =========================================

    public Optional<User> findById(int id) throws SQLException {

        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // FIND USER BY USERNAME
    // =========================================

    public Optional<User> findByUsername(String username)
            throws SQLException {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // FIND USER BY EMAIL
    // =========================================

    public Optional<User> findByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // CHECK USERNAME
    // =========================================

    public boolean existsByUsername(String username) throws SQLException {

        String sql = "SELECT 1 FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // =========================================
    // CHECK EMAIL
    // =========================================

    public boolean existsByEmail(String email) throws SQLException {

        String sql = "SELECT 1 FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // =========================================
    // UPDATE USER
    // =========================================

    public boolean update(User user) throws SQLException {

        String sql = """
                UPDATE users
                SET full_name = ?,
                    username = ?,
                    email = ?,
                    password_hash = ?,
                    role = ?,
                    is_active = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getEmail());
            statement.setString(4, user.getPasswordHash());
            statement.setString(5, user.getRole().name());
            statement.setBoolean(6, user.isActive());
            statement.setInt(7, user.getId());

            return statement.executeUpdate() > 0;
        }
    }

    // =========================================
    // MAP RESULT SET TO USER OBJECT
    // =========================================

    private User mapUser(ResultSet result) throws SQLException {

        User user = new User();

        user.setId(result.getInt("id"));
        user.setFullName(result.getString("full_name"));
        user.setUsername(result.getString("username"));
        user.setEmail(result.getString("email"));
        user.setPasswordHash(result.getString("password_hash"));

        user.setRole(
                UserRole.valueOf(result.getString("role"))
        );

        Timestamp timestamp = result.getTimestamp("created_at");

        if (timestamp != null) {
            user.setCreatedAt(timestamp.toLocalDateTime());
        }

        user.setActive(result.getBoolean("is_active"));

        return user;
    }
}
