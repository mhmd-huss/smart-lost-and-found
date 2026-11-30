
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.Message;

public class MessageDAO {

    // =========================================
    // INSERT MESSAGE
    // =========================================

    public int insert(Message message) throws SQLException {

        String insertSql = """
                INSERT INTO messages
                (conversation_id, sender_id, message_text)
                VALUES (?, ?, ?)
                """;

        String updateConversationSql = """
                UPDATE conversations
                SET updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // 1. Insert the message
                try (PreparedStatement statement =
                        connection.prepareStatement(
                                insertSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(1, message.getConversationId());
                    statement.setInt(2, message.getSenderId());
                    statement.setString(3, message.getMessageText());

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Message creation failed. No ID returned."
                            );
                        }

                        message.setId(keys.getInt(1));
                    }
                }

                // 2. Update conversation activity timestamp
                try (PreparedStatement statement =
                        connection.prepareStatement(updateConversationSql)) {

                    statement.setInt(1, message.getConversationId());
                    statement.executeUpdate();
                }

                connection.commit();

                return message.getId();

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }

    // =========================================
    // FIND MESSAGES BY CONVERSATION
    // =========================================

    public List<Message> findByConversationId(int conversationId)
            throws SQLException {

        String sql = """
                SELECT *
                FROM messages
                WHERE conversation_id = ?
                ORDER BY sent_at ASC, id ASC
                """;

        List<Message> messages = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, conversationId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Message message = new Message();

                    message.setId(result.getInt("id"));
                    message.setConversationId(
                            result.getInt("conversation_id")
                    );
                    message.setSenderId(result.getInt("sender_id"));
                    message.setMessageText(
                            result.getString("message_text")
                    );

                    Timestamp sentAt = result.getTimestamp("sent_at");
                    Timestamp readAt = result.getTimestamp("read_at");

                    if (sentAt != null) {
                        message.setSentAt(sentAt.toLocalDateTime());
                    }

                    if (readAt != null) {
                        message.setReadAt(readAt.toLocalDateTime());
                    }

                    messages.add(message);
                }
            }
        }

        return messages;
    }

    // =========================================
    // MARK INCOMING MESSAGES AS READ
    // =========================================

    public int markMessagesAsRead(
            int conversationId,
            int currentUserId) throws SQLException {

        String sql = """
                UPDATE messages
                SET read_at = CURRENT_TIMESTAMP
                WHERE conversation_id = ?
                    AND sender_id <> ?
                    AND read_at IS NULL
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, conversationId);
            statement.setInt(2, currentUserId);

            return statement.executeUpdate();
        }
    }

    // =========================================
    // COUNT UNREAD MESSAGES FOR A USER
    // =========================================

    public int countUnreadMessages(int userId) throws SQLException {

        String sql = """
                SELECT COUNT(*) AS unread_count
                FROM messages m

                JOIN conversations conv
                    ON m.conversation_id = conv.id

                JOIN claims c
                    ON conv.claim_id = c.id

                JOIN item_reports r
                    ON c.found_report_id = r.id

                WHERE m.sender_id <> ?
                    AND m.read_at IS NULL
                    AND c.status = 'APPROVED'
                    AND (c.claimant_id = ? OR r.reporter_id = ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, userId);
            statement.setInt(3, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("unread_count");
                }
            }
        }

        return 0;
    }
}
