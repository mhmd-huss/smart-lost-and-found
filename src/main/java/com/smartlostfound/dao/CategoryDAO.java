
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.Category;

public class CategoryDAO {

    // =========================================
    // FIND ALL CATEGORIES
    // =========================================

    public List<Category> findAll() throws SQLException {

        String sql = "SELECT * FROM categories ORDER BY name";

        List<Category> categories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                categories.add(mapCategory(result));
            }
        }

        return categories;
    }

    // =========================================
    // FIND CATEGORY BY ID
    // =========================================

    public Optional<Category> findById(int id) throws SQLException {

        String sql = "SELECT * FROM categories WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapCategory(result));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // FIND CATEGORY BY NAME
    // =========================================

    public Optional<Category> findByName(String name)
            throws SQLException {

        String sql = "SELECT * FROM categories WHERE name = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapCategory(result));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // MAP RESULT SET TO CATEGORY
    // =========================================

    private Category mapCategory(ResultSet result) throws SQLException {

        return new Category(
                result.getInt("id"),
                result.getString("name"),
                result.getString("description")
        );
    }
}
