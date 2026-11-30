
package com.smartlostfound.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.dao.ClaimDAO;
import com.smartlostfound.dao.ConversationDAO;
import com.smartlostfound.dao.ItemReportDAO;
import com.smartlostfound.dao.MessageDAO;
import com.smartlostfound.dao.UserDAO;

import com.smartlostfound.model.Claim;
import com.smartlostfound.model.Conversation;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.Message;
import com.smartlostfound.model.User;

public class MessagingService {

    private final ConversationDAO conversationDAO;
    private final MessageDAO messageDAO;
    private final ClaimDAO claimDAO;
    private final ItemReportDAO reportDAO;
    private final UserDAO userDAO;

    public MessagingService() {

        this.conversationDAO = new ConversationDAO();
        this.messageDAO = new MessageDAO();
        this.claimDAO = new ClaimDAO();
        this.reportDAO = new ItemReportDAO();
        this.userDAO = new UserDAO();
    }

    // =========================================
    // GET OR CREATE CONVERSATION
    // =========================================

    public Conversation getOrCreateConversation(
            int claimId,
            User currentUser) throws SQLException {

        validateUser(currentUser);

        Claim claim = claimDAO.findById(claimId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Claim not found.")
                );

        validateApprovedClaim(claim);
        validateParticipant(claim, currentUser);

        Optional<Conversation> conversation =
                conversationDAO.findOrCreateForApprovedClaim(
                        claimId,
                        currentUser.getId()
                );

        return conversation.orElseThrow(() ->
                new SecurityException(
                        "You are not allowed to access this conversation."
                )
        );
    }

    // =========================================
    // SEND MESSAGE
    // =========================================

    public int sendMessage(
            int conversationId,
            String messageText,
            User currentUser) throws SQLException {

        validateUser(currentUser);

        if (messageText == null || messageText.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty."
            );
        }

        String cleanMessage = messageText.trim();

        if (cleanMessage.length() > 2000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 2000 characters."
            );
        }

        // Verify conversation access before sending.
        getAuthorizedConversation(conversationId, currentUser);

        Message message = new Message();

        message.setConversationId(conversationId);
        message.setSenderId(currentUser.getId());
        message.setMessageText(cleanMessage);

        return messageDAO.insert(message);
    }

    // =========================================
    // GET CONVERSATION MESSAGES
    // =========================================

    public List<Message> getMessages(
            int conversationId,
            User currentUser) throws SQLException {

        validateUser(currentUser);

        getAuthorizedConversation(conversationId, currentUser);

        return messageDAO.findByConversationId(conversationId);
    }

    // =========================================
    // MARK MESSAGES AS READ
    // =========================================

    public int markMessagesAsRead(
            int conversationId,
            User currentUser) throws SQLException {

        validateUser(currentUser);

        getAuthorizedConversation(conversationId, currentUser);

        return messageDAO.markMessagesAsRead(
                conversationId,
                currentUser.getId()
        );
    }

    // =========================================
    // COUNT UNREAD MESSAGES
    // =========================================

    public int countUnreadMessages(User currentUser)
            throws SQLException {

        validateUser(currentUser);

        return messageDAO.countUnreadMessages(
                currentUser.getId()
        );
    }

    // =========================================
    // GET AUTHORIZED CONVERSATION
    // =========================================

    private Conversation getAuthorizedConversation(
            int conversationId,
            User currentUser) throws SQLException {

        Conversation conversation = conversationDAO.findById(
                conversationId
        ).orElseThrow(() ->
                new IllegalArgumentException(
                        "Conversation not found."
                )
        );

        Claim claim = claimDAO.findById(
                conversation.getClaimId()
        ).orElseThrow(() ->
                new IllegalStateException(
                        "Associated claim does not exist."
                )
        );

        validateApprovedClaim(claim);
        validateParticipant(claim, currentUser);

        return conversation;
    }

    // =========================================
    // VALIDATE APPROVED CLAIM
    // =========================================

    private void validateApprovedClaim(Claim claim) {

        if (claim.getStatus() !=
                com.smartlostfound.model.enums.ClaimStatus.APPROVED) {

            throw new SecurityException(
                    "Messaging is only available for approved claims."
            );
        }
    }

    // =========================================
    // VALIDATE PARTICIPANT
    // =========================================

    private void validateParticipant(
            Claim claim,
            User currentUser) throws SQLException {

        ItemReport report = reportDAO.findById(
                claim.getFoundReport().getId()
        ).orElseThrow(() ->
                new IllegalStateException(
                        "Associated found report does not exist."
                )
        );

        boolean isClaimant =
                claim.getClaimant().getId() == currentUser.getId();

        boolean isReportOwner =
                report.getReporter().getId() == currentUser.getId();

        if (!isClaimant && !isReportOwner) {
            throw new SecurityException(
                    "You are not a participant in this conversation."
            );
        }
    }

    // =========================================
    // VALIDATE USER
    // =========================================

    private void validateUser(User user) throws SQLException {

        if (user == null || user.getId() <= 0) {
            throw new SecurityException(
                    "A valid authenticated user is required."
            );
        }

        User databaseUser = userDAO.findById(user.getId())
                .orElseThrow(() ->
                        new SecurityException(
                                "User account does not exist."
                        )
                );

        if (!databaseUser.isActive()) {
            throw new SecurityException(
                    "Your account has been deactivated."
            );
        }

        if (databaseUser.getRole() != user.getRole()) {
            throw new SecurityException(
                    "Your account permissions have changed. Please log in again."
            );
        }
    }
}
