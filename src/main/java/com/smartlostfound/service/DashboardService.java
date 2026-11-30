
package com.smartlostfound.service;

import com.smartlostfound.dao.DashboardDAO;
import com.smartlostfound.model.DashboardStats;

import java.sql.SQLException;
import com.smartlostfound.model.DashboardActivity;
import java.util.List;

public class DashboardService {

    private final DashboardDAO dashboardDAO;

    public DashboardService() {
        this.dashboardDAO = new DashboardDAO();
    }

    public DashboardStats getDashboardStats() throws SQLException {

        DashboardStats stats = dashboardDAO.getDashboardStats();

        if (stats == null) {
            throw new SQLException("Could not load dashboard statistics.");
        }

        stats.setMonthlyReportCounts(
                dashboardDAO.getMonthlyReportCounts()
        );

        return stats;
    }

    public List<DashboardActivity> getRecentActivities(int limit)
            throws SQLException {

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Activity limit must be between 1 and 100."
            );
        }

        return dashboardDAO.getRecentActivities(limit);
    }
}
