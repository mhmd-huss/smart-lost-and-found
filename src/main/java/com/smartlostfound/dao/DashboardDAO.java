
package com.smartlostfound.dao;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.DashboardStats;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

import com.smartlostfound.model.DashboardActivity;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    // Retrieve the four main dashboard statistics.
    public DashboardStats getDashboardStats() throws SQLException {

        String sql = """
                SELECT
                    (SELECT COUNT(*)
                     FROM item_reports
                     WHERE report_type = 'LOST') AS total_lost,

                    (SELECT COUNT(*)
                     FROM item_reports
                     WHERE report_type = 'FOUND') AS total_found,

                    (SELECT COUNT(*)
                     FROM item_reports
                     WHERE status = 'RETURNED') AS successful_returns,

                    (SELECT COUNT(*)
                     FROM claims
                     WHERE status IN ('PENDING', 'UNDER_REVIEW'))
                     AS pending_claims
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                DashboardStats stats = new DashboardStats();

                stats.setTotalLostReports(
                        resultSet.getInt("total_lost")
                );

                stats.setTotalFoundReports(
                        resultSet.getInt("total_found")
                );

                stats.setSuccessfulReturns(
                        resultSet.getInt("successful_returns")
                );

                stats.setPendingClaims(
                        resultSet.getInt("pending_claims")
                );

                return stats;
            }
        }

        return new DashboardStats();
    }

    // Retrieve monthly lost/found report counts for the last six months.
    public Map<YearMonth, int[]> getMonthlyReportCounts()
            throws SQLException {

        Map<YearMonth, int[]> monthlyCounts = new LinkedHashMap<>();

        YearMonth currentMonth = YearMonth.now();
        YearMonth firstMonth = currentMonth.minusMonths(5);

        // Initialize all six months with zero values.
        for (int i = 0; i < 6; i++) {
            YearMonth month = firstMonth.plusMonths(i);
            monthlyCounts.put(month, new int[]{0, 0});
        }

        LocalDate startDate = firstMonth.atDay(1);
        LocalDate endDate = currentMonth.plusMonths(1).atDay(1);

        String sql = """
                SELECT
                    YEAR(created_at) AS report_year,
                    MONTH(created_at) AS report_month,
                    report_type,
                    COUNT(*) AS total
                FROM item_reports
                WHERE created_at >= ?
                  AND created_at < ?
                GROUP BY
                    YEAR(created_at),
                    MONTH(created_at),
                    report_type
                ORDER BY report_year, report_month
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(startDate));
            statement.setDate(2, Date.valueOf(endDate));

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    YearMonth month = YearMonth.of(
                            resultSet.getInt("report_year"),
                            resultSet.getInt("report_month")
                    );

                    String reportType =
                            resultSet.getString("report_type");

                    int total = resultSet.getInt("total");

                    int[] counts = monthlyCounts.get(month);

                    if (counts == null) {
                        continue;
                    }

                    if ("LOST".equals(reportType)) {
                        counts[0] = total;
                    } else if ("FOUND".equals(reportType)) {
                        counts[1] = total;
                    }
                }
            }
        }

        return monthlyCounts;
    }


    public List<DashboardActivity> getRecentActivities(int limit)
            throws SQLException {

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Activity limit must be between 1 and 100."
            );
        }

        String sql = """
                SELECT activity, item, activity_time
                FROM (
                    SELECT
                        CASE
                            WHEN report_type = 'LOST'
                            THEN 'New lost item reported'
                            ELSE 'New found item reported'
                        END AS activity,
                        title AS item,
                        created_at AS activity_time
                    FROM item_reports

                    UNION ALL

                    SELECT
                        'Claim submitted' AS activity,
                        ir.title AS item,
                        c.submitted_at AS activity_time
                    FROM claims c
                    JOIN item_reports ir
                        ON c.found_report_id = ir.id

                    UNION ALL

                    SELECT
                        CASE
                            WHEN c.status = 'APPROVED'
                            THEN 'Claim approved'
                            WHEN c.status = 'REJECTED'
                            THEN 'Claim rejected'
                            ELSE 'Claim reviewed'
                        END AS activity,
                        ir.title AS item,
                        c.reviewed_at AS activity_time
                    FROM claims c
                    JOIN item_reports ir
                        ON c.found_report_id = ir.id
                    WHERE c.reviewed_at IS NOT NULL

                    UNION ALL

                    SELECT
                        'Item successfully returned' AS activity,
                        ir.title AS item,
                        c.returned_at AS activity_time
                    FROM claims c
                    JOIN item_reports ir
                        ON c.found_report_id = ir.id
                    WHERE c.returned_at IS NOT NULL
                ) AS activities
                ORDER BY activity_time DESC
                LIMIT ?
                """;

        List<DashboardActivity> activities = new ArrayList<>();

        try (Connection connection =
                    DatabaseConnection.getConnection();
            PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Timestamp timestamp =
                            resultSet.getTimestamp("activity_time");

                    LocalDateTime activityTime =
                            timestamp == null
                                    ? null
                                    : timestamp.toLocalDateTime();

                    DashboardActivity activity =
                            new DashboardActivity(
                                    resultSet.getString("activity"),
                                    resultSet.getString("item"),
                                    activityTime
                            );

                    activities.add(activity);
                }
            }
        }

        return activities;
    }

}
