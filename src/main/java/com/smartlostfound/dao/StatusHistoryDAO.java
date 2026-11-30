
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.StatusHistory;
import com.smartlostfound.model.User;

public class StatusHistoryDAO {

    // =========================================
    // FIND ITEM REPORT HISTORY
    // =========================================

    public List<StatusHistory> findItemHistory(int reportId)
            throws SQLException {

        String sql = """
                SELECT
                    h.*,
                    u.full_name AS changed_by_name
                FROM item_status_history h
                LEFT JOIN users u ON h.changed_by = u.id
                WHERE h.report_id = ?
                ORDER BY h.changed_at ASC
                """;

        List<StatusHistory> history = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reportId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    history.add(mapHistory(result, "ITEM_REPORT"));
                }
            }
        }

        return history;
    }

    // =========================================
    // FIND CLAIM HISTORY
    // =========================================

    public List<StatusHistory> findClaimHistory(int claimId)
            throws SQLException {

        String sql = """
                SELECT
                    h.*,
                    u.full_name AS changed_by_name
                FROM claim_status_history h
                LEFT JOIN users u ON h.changed_by = u.id
                WHERE h.claim_id = ?
                ORDER BY h.changed_at ASC
                """;

        List<StatusHistory> history = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, claimId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    history.add(mapHistory(result, "CLAIM"));
                }
            }
        }

        return history;
    }

    // =========================================
    // MAP RESULT SET TO HISTORY OBJECT
    // =========================================

    private StatusHistory mapHistory(
            ResultSet result,
            String recordType) throws SQLException {

        StatusHistory history = new StatusHistory();

        history.setId(result.getInt("id"));
        history.setRecordType(recordType);

        if (recordType.equals("ITEM_REPORT")) {
            history.setRecordId(result.getInt("report_id"));
        } else {
            history.setRecordId(result.getInt("claim_id"));
        }

        history.setOldStatus(result.getString("old_status"));
        history.setNewStatus(result.getString("new_status"));
        history.setReason(result.getString("reason"));

        // The user who performed the change
        int userId = result.getInt("changed_by");

        if (!result.wasNull()) {

            User user = new User();

            user.setId(userId);
            user.setFullName(result.getString("changed_by_name"));

            history.setChangedBy(user);
        }

        Timestamp timestamp = result.getTimestamp("changed_at");

        if (timestamp != null) {
            history.setChangedAt(timestamp.toLocalDateTime());
        }

        return history;
    }
}
