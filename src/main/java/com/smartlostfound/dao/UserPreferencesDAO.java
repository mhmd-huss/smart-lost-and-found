package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.UserPreferences;

public class UserPreferencesDAO {

    // =========================================
    // FIND PREFERENCES
    // =========================================

    public Optional<UserPreferences> findByUserId(int userId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM user_preferences
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    UserPreferences preferences = new UserPreferences();

                    preferences.setUserId(
                            result.getInt("user_id")
                    );

                    preferences.setMatchNotifications(
                            result.getBoolean("match_notifications")
                    );

                    preferences.setClaimNotifications(
                            result.getBoolean("claim_notifications")
                    );

                    preferences.setReportNotifications(
                            result.getBoolean("report_notifications")
                    );

                    preferences.setEmailNotifications(
                            result.getBoolean("email_notifications")
                    );

                    preferences.setDateFormat(
                            result.getString("date_format")
                    );

                    preferences.setDashboardLayout(
                            result.getString("dashboard_layout")
                    );

                    preferences.setLanguage(result.getString("language"));

                    preferences.setPublicProfile(
                            result.getBoolean("public_profile")
                    );

                    preferences.setShowEmail(
                            result.getBoolean("show_email")
                    );

                    return Optional.of(preferences);
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // INSERT OR UPDATE PREFERENCES
    // =========================================

    public boolean save(UserPreferences preferences)
            throws SQLException {

        if (preferences == null || preferences.getUserId() <= 0) {
                throw new IllegalArgumentException(
                        "Valid user preferences are required."
                );
        }

        String sql = """
                INSERT INTO user_preferences (
                    user_id,
                    match_notifications,
                    claim_notifications,
                    report_notifications,
                    email_notifications,
                    date_format,
                    dashboard_layout,
                    language,
                    public_profile,
                    show_email
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    match_notifications = VALUES(match_notifications),
                    claim_notifications = VALUES(claim_notifications),
                    report_notifications = VALUES(report_notifications),
                    email_notifications = VALUES(email_notifications),
                    date_format = VALUES(date_format),
                    dashboard_layout = VALUES(dashboard_layout),
                    language = VALUES(language),
                    public_profile = VALUES(public_profile),
                    show_email = VALUES(show_email)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, preferences.getUserId());
                statement.setBoolean(2, preferences.isMatchNotifications());
                statement.setBoolean(3, preferences.isClaimNotifications());
                statement.setBoolean(4, preferences.isReportNotifications());
                statement.setBoolean(5, preferences.isEmailNotifications());
                statement.setString(6, preferences.getDateFormat());
                statement.setString(7, preferences.getDashboardLayout());
                statement.setString(8, preferences.getLanguage());
                statement.setBoolean(9, preferences.isPublicProfile());
                statement.setBoolean(10, preferences.isShowEmail());

            return statement.executeUpdate() > 0;
        }
    }
}