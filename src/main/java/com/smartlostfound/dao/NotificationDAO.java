
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.Notification;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.NotificationType;

public class NotificationDAO {

    // =========================================
    // INSERT NOTIFICATION
    // =========================================

    public int insert(Notification notification) throws SQLException {

        String sql = """
                INSERT INTO notifications
                (recipient_id, title, message, type, is_read)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, notification.getRecipient().getId());
            statement.setString(2, notification.getTitle());
            statement.setString(3, notification.getMessage());
            statement.setString(4, notification.getType().name());
            statement.setBoolean(5, notification.isRead());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int id = keys.getInt(1);
                    notification.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException(
                "Creating notification failed. No ID returned."
        );
    }

    // =========================================
    // FIND NOTIFICATIONS BY USER
    // =========================================

    public List<Notification> findByRecipientId(int recipientId)
            throws SQLException {

        String sql = """
                SELECT
                    n.*,
                    u.full_name,
                    u.username,
                    u.email
                FROM notifications n
                JOIN users u ON n.recipient_id = u.id
                WHERE n.recipient_id = ?
                ORDER BY n.created_at DESC
                """;

        List<Notification> notifications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recipientId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    notifications.add(mapNotification(result));
                }
            }
        }

        return notifications;
    }

    // =========================================
    // FIND UNREAD NOTIFICATIONS
    // =========================================

    public List<Notification> findUnreadByRecipientId(int recipientId)
            throws SQLException {

        String sql = """
                SELECT
                    n.*,
                    u.full_name,
                    u.username,
                    u.email
                FROM notifications n
                JOIN users u ON n.recipient_id = u.id
                WHERE n.recipient_id = ?
                AND n.is_read = FALSE
                ORDER BY n.created_at DESC
                """;

        List<Notification> notifications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recipientId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    notifications.add(mapNotification(result));
                }
            }
        }

        return notifications;
    }

    // =========================================
    // COUNT UNREAD NOTIFICATIONS
    // =========================================

    public int countUnread(int recipientId) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM notifications
                WHERE recipient_id = ?
                AND is_read = FALSE
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recipientId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt(1);
                }
            }
        }

        return 0;
    }

    // =========================================
    // MARK ONE NOTIFICATION AS READ
    // =========================================

    public boolean markAsRead(int notificationId, int recipientId)
            throws SQLException {

        String sql = """
                UPDATE notifications
                SET is_read = TRUE
                WHERE id = ?
                AND recipient_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notificationId);
            statement.setInt(2, recipientId);

            return statement.executeUpdate() > 0;
        }
    }

    // =========================================
    // MARK ALL NOTIFICATIONS AS READ
    // =========================================

    public int markAllAsRead(int recipientId) throws SQLException {

        String sql = """
                UPDATE notifications
                SET is_read = TRUE
                WHERE recipient_id = ?
                AND is_read = FALSE
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recipientId);

            return statement.executeUpdate();
        }
    }

    // =========================================
    // DELETE NOTIFICATION
    // =========================================

    public boolean delete(int notificationId, int recipientId)
            throws SQLException {

        String sql = """
                DELETE FROM notifications
                WHERE id = ?
                AND recipient_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notificationId);
            statement.setInt(2, recipientId);

            return statement.executeUpdate() > 0;
        }
    }

    // =========================================
    // MAP RESULT SET TO NOTIFICATION
    // =========================================

    private Notification mapNotification(ResultSet result)
            throws SQLException {

        User recipient = new User();

        recipient.setId(result.getInt("recipient_id"));
        recipient.setFullName(result.getString("full_name"));
        recipient.setUsername(result.getString("username"));
        recipient.setEmail(result.getString("email"));

        Notification notification = new Notification();

        notification.setId(result.getInt("id"));
        notification.setRecipient(recipient);
        notification.setTitle(result.getString("title"));
        notification.setMessage(result.getString("message"));

        notification.setType(
                NotificationType.valueOf(result.getString("type"))
        );

        notification.setRead(result.getBoolean("is_read"));

        Timestamp timestamp = result.getTimestamp("created_at");

        if (timestamp != null) {
            notification.setCreatedAt(timestamp.toLocalDateTime());
        }

        return notification;
    }
}
