
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.Conversation;

public class ConversationDAO {

    // =========================================
    // FIND OR CREATE CONVERSATION
    // =========================================

    public Optional<Conversation> findOrCreateForApprovedClaim(
            int claimId,
            int userId) throws SQLException {

        String insertSql = """
                INSERT IGNORE INTO conversations (claim_id)
                SELECT c.id
                FROM claims c
                JOIN item_reports r
                    ON c.found_report_id = r.id
                WHERE c.id = ?
                    AND c.status = 'APPROVED'
                    AND (c.claimant_id = ? OR r.reporter_id = ?)
                """;

        String selectSql = """
                SELECT
                    conv.id,
                    conv.claim_id,
                    conv.created_at,
                    conv.updated_at
                FROM conversations conv
                JOIN claims c
                    ON conv.claim_id = c.id
                JOIN item_reports r
                    ON c.found_report_id = r.id
                WHERE c.id = ?
                    AND c.status = 'APPROVED'
                    AND (c.claimant_id = ? OR r.reporter_id = ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Create the conversation if it does not already exist.
            try (PreparedStatement statement =
                    connection.prepareStatement(insertSql)) {

                statement.setInt(1, claimId);
                statement.setInt(2, userId);
                statement.setInt(3, userId);

                statement.executeUpdate();
            }

            // Retrieve the conversation.
            try (PreparedStatement statement =
                    connection.prepareStatement(selectSql)) {

                statement.setInt(1, claimId);
                statement.setInt(2, userId);
                statement.setInt(3, userId);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        Conversation conversation = new Conversation();

                        conversation.setId(result.getInt("id"));
                        conversation.setClaimId(
                                result.getInt("claim_id")
                        );

                        Timestamp createdAt =
                                result.getTimestamp("created_at");

                        Timestamp updatedAt =
                                result.getTimestamp("updated_at");

                        if (createdAt != null) {
                            conversation.setCreatedAt(
                                    createdAt.toLocalDateTime()
                            );
                        }

                        if (updatedAt != null) {
                            conversation.setUpdatedAt(
                                    updatedAt.toLocalDateTime()
                            );
                        }

                        return Optional.of(conversation);
                    }
                }
            }
        }

        // Claim is not approved, or the user is not a participant.
        return Optional.empty();
    }

    public Optional<Conversation> findById(int conversationId)
            throws SQLException {

        String sql = """
                SELECT id, claim_id, created_at, updated_at
                FROM conversations
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, conversationId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    Conversation conversation = new Conversation();

                    conversation.setId(result.getInt("id"));
                    conversation.setClaimId(result.getInt("claim_id"));

                    Timestamp createdAt = result.getTimestamp("created_at");
                    Timestamp updatedAt = result.getTimestamp("updated_at");

                    if (createdAt != null) {
                        conversation.setCreatedAt(createdAt.toLocalDateTime());
                    }

                    if (updatedAt != null) {
                        conversation.setUpdatedAt(updatedAt.toLocalDateTime());
                    }

                    return Optional.of(conversation);
                }
            }
        }

        return Optional.empty();
    }
}
