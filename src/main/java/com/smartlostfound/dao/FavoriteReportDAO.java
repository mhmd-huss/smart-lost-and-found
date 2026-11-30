package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.database.DatabaseConnection;

public class FavoriteReportDAO {

    // ADD FAVORITE

    public boolean addFavorite(
            int userId,
            int reportId) throws SQLException {

        String sql = """
                INSERT IGNORE INTO favorite_reports
                (user_id, report_id)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, reportId);

            return statement.executeUpdate() > 0;
        }
    }

    // REMOVE FAVORITE

    public boolean removeFavorite(
            int userId,
            int reportId) throws SQLException {

        String sql = """
                DELETE FROM favorite_reports
                WHERE user_id = ? AND report_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, reportId);

            return statement.executeUpdate() > 0;
        }
    }

    // CHECK WHETHER A REPORT IS FAVORITED

    public boolean isFavorite(
            int userId,
            int reportId) throws SQLException {

        String sql = """
                SELECT 1
                FROM favorite_reports
                WHERE user_id = ? AND report_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, reportId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    // FIND ALL FAVORITE REPORT IDS FOR A USER

    public List<Integer> findFavoriteReportIds(
            int userId) throws SQLException {

        String sql = """
                SELECT report_id
                FROM favorite_reports
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        List<Integer> reportIds = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    reportIds.add(result.getInt("report_id"));
                }
            }
        }

        return reportIds;
    }
}