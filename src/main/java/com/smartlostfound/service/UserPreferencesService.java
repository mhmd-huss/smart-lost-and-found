package com.smartlostfound.service;

import java.sql.SQLException;

import com.smartlostfound.dao.UserPreferencesDAO;
import com.smartlostfound.model.UserPreferences;
import com.smartlostfound.dao.UserDAO;

public class UserPreferencesService {

    private final UserPreferencesDAO preferencesDAO;
    private final UserDAO userDAO;

    public UserPreferencesService() {
        this.preferencesDAO = new UserPreferencesDAO();
        this.userDAO = new UserDAO();
    }

    // =========================================
    // GET PREFERENCES
    // =========================================

    public UserPreferences getPreferences(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        return preferencesDAO.findByUserId(userId)
                .orElseGet(() -> new UserPreferences(userId));
    }

    // =========================================
    // SAVE PREFERENCES
    // =========================================

    public boolean savePreferences(UserPreferences preferences)
            throws SQLException {

        if (preferences == null || preferences.getUserId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid preferences."
            );
        }

        var user = userDAO.findById(preferences.getUserId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "User account does not exist."
                ));

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "Inactive accounts cannot update preferences."
            );
        }

        if (!isValidDateFormat(preferences.getDateFormat())) {
            throw new IllegalArgumentException(
                    "Invalid date format."
            );
        }

        if (!isValidDashboardLayout(preferences.getDashboardLayout())) {
            throw new IllegalArgumentException(
                    "Invalid dashboard layout."
            );
        }

        return preferencesDAO.save(preferences);
    }

    private boolean isValidDateFormat(String format) {

        return format != null && (
                format.equals("DD/MM/YYYY") ||
                format.equals("MM/DD/YYYY") ||
                format.equals("YYYY-MM-DD")
        );
    }

    private boolean isValidDashboardLayout(String layout) {

        return layout != null && (
                layout.equals("Standard") ||
                layout.equals("Compact")
        );
    }
}