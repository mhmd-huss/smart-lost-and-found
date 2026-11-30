package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.SavedSearch;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;

public class SavedSearchDAO {

    // INSERT SAVED SEARCH

    public int insert(SavedSearch savedSearch)
            throws SQLException {

        String sql = """
                INSERT INTO saved_searches
                (user_id, name, keyword, report_type,
                 category_id, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             java.sql.Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, savedSearch.getUserId());
            statement.setString(2, savedSearch.getName());
            statement.setString(3, savedSearch.getKeyword());

            if (savedSearch.getReportType() != null) {
                statement.setString(
                        4,
                        savedSearch.getReportType().name()
                );
            } else {
                statement.setNull(4, Types.VARCHAR);
            }

            if (savedSearch.getCategoryId() != null) {
                statement.setInt(5, savedSearch.getCategoryId());
            } else {
                statement.setNull(5, Types.INTEGER);
            }

            if (savedSearch.getStatus() != null) {
                statement.setString(
                        6,
                        savedSearch.getStatus().name()
                );
            } else {
                statement.setNull(6, Types.VARCHAR);
            }

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int id = keys.getInt(1);
                    savedSearch.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException(
                "Saving search failed. No ID returned."
        );
    }

    // FIND ALL SAVED SEARCHES FOR A USER

    public List<SavedSearch> findByUserId(int userId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM saved_searches
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        List<SavedSearch> searches = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    searches.add(mapSavedSearch(result));
                }
            }
        }

        return searches;
    }

    // FIND ONE SAVED SEARCH

    public Optional<SavedSearch> findById(
            int searchId,
            int userId) throws SQLException {

        String sql = """
                SELECT *
                FROM saved_searches
                WHERE id = ? AND user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, searchId);
            statement.setInt(2, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapSavedSearch(result));
                }
            }
        }

        return Optional.empty();
    }

    // DELETE SAVED SEARCH

    public boolean delete(int searchId, int userId)
            throws SQLException {

        String sql = """
                DELETE FROM saved_searches
                WHERE id = ? AND user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, searchId);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // MAP RESULT SET

    private SavedSearch mapSavedSearch(ResultSet result)
            throws SQLException {

        SavedSearch savedSearch = new SavedSearch();

        savedSearch.setId(result.getInt("id"));
        savedSearch.setUserId(result.getInt("user_id"));
        savedSearch.setName(result.getString("name"));
        savedSearch.setKeyword(result.getString("keyword"));

        String reportType = result.getString("report_type");

        if (reportType != null) {
            savedSearch.setReportType(
                    ReportType.valueOf(reportType)
            );
        }

        int categoryId = result.getInt("category_id");

        if (!result.wasNull()) {
            savedSearch.setCategoryId(categoryId);
        }

        String status = result.getString("status");

        if (status != null) {
            savedSearch.setStatus(
                    ItemStatus.valueOf(status)
            );
        }

        Timestamp timestamp = result.getTimestamp("created_at");

        if (timestamp != null) {
            savedSearch.setCreatedAt(
                    timestamp.toLocalDateTime()
            );
        }

        return savedSearch;
    }
}