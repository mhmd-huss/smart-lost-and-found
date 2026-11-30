
package com.smartlostfound.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import com.smartlostfound.dao.ItemReportDAO;
import com.smartlostfound.dao.NotificationDAO;
import com.smartlostfound.model.Claim;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.Notification;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ClaimStatus;
import com.smartlostfound.model.enums.NotificationType;
import com.smartlostfound.model.UserPreferences;
import com.smartlostfound.dao.UserDAO;

public class NotificationService {

        private final NotificationDAO notificationDAO;
        private final ItemReportDAO reportDAO;
        private final UserDAO userDAO;
        private final UserPreferencesService preferencesService;

        public NotificationService() {
                this.notificationDAO = new NotificationDAO();
                this.reportDAO = new ItemReportDAO();
                this.userDAO = new UserDAO();
                this.preferencesService = new UserPreferencesService();
        }

        // =========================================
        // CREATE NOTIFICATION
        // =========================================

        public void createNotification(
                        User recipient,
                        String title,
                        String message,
                        NotificationType type) throws SQLException {

                User databaseRecipient = validateRecipient(recipient);

                if (title == null || title.isBlank()
                        || message == null || message.isBlank()
                        || type == null) {

                        throw new IllegalArgumentException(
                                "Notification information is incomplete."
                        );
                }

                // Load the recipient's saved preferences
                UserPreferences preferences =
                        preferencesService.getPreferences(databaseRecipient.getId());

                // Check whether this notification type is enabled
                boolean enabled = switch (type) {
                        case MATCH -> preferences.isMatchNotifications();
                        case CLAIM -> preferences.isClaimNotifications();
                        case REPORT -> preferences.isReportNotifications();
                        case SYSTEM -> true;
                };

                // Do not create disabled notifications
                if (!enabled) {
                        return;
                }

                Notification notification = new Notification(
                        0,
                        databaseRecipient,
                        title.trim(),
                        message.trim(),
                        type,
                        false,
                        LocalDateTime.now()
                );

                notificationDAO.insert(notification);
        }

        // =========================================
        // NOTIFY ABOUT POSSIBLE MATCH
        // =========================================

        public void notifyPossibleMatch(
                LostReport lostReport,
                FoundReport foundReport,
                double score) throws SQLException {

                if (lostReport == null || foundReport == null) {
                throw new IllegalArgumentException(
                        "Both reports are required."
                );
                }

                if (score < 0 || score > 100) {
                throw new IllegalArgumentException(
                        "Match score must be between 0 and 100."
                );
                }

                String percentage = String.format(
                        Locale.ROOT, "%.0f%%", score
                );

                // Notify the person who reported the lost item
                createNotification(
                        lostReport.getReporter(),
                        "Possible Item Match",
                        "A found item may match your lost report: "
                                + lostReport.getTitle()
                                + ". Similarity score: " + percentage + ".",
                        NotificationType.MATCH
                );

                // Notify the person who reported the found item
                createNotification(
                        foundReport.getReporter(),
                        "Possible Item Match",
                        "Your found item may match a lost report: "
                                + foundReport.getTitle()
                                + ". Similarity score: " + percentage + ".",
                        NotificationType.MATCH
                );
        }

        // =========================================
        // NOTIFY ABOUT NEW CLAIM
        // =========================================

        public void notifyClaimSubmitted(Claim claim) throws SQLException {

                if (claim == null ||
                        claim.getFoundReport() == null ||
                        claim.getFoundReport().getReporter() == null) {
                throw new IllegalArgumentException(
                        "Valid claim information is required."
                );
                }

                User reporter = claim.getFoundReport().getReporter();

                createNotification(
                        reporter,
                        "New Claim Received",
                        "Someone has submitted a claim for your found item: "
                                + claim.getFoundReport().getTitle() + ".",
                        NotificationType.CLAIM
                );
        }

        // =========================================
        // NOTIFY WHEN CLAIM ENTERS REVIEW
        // =========================================

        public void notifyClaimUnderReview(Claim claim) throws SQLException {

                if (claim == null || claim.getClaimant() == null
                        || claim.getFoundReport() == null) {

                        throw new IllegalArgumentException(
                                "Valid claim information is required."
                        );
                }

                createNotification(
                        claim.getClaimant(),
                        "Claim Under Review",
                        "Your claim for "
                                + claim.getFoundReport().getTitle()
                                + " is now being reviewed.",
                        NotificationType.CLAIM
                );
        }

        // =========================================
        // NOTIFY ABOUT CLAIM DECISION
        // =========================================

        public void notifyClaimDecision(Claim claim) throws SQLException {

                if (claim == null ||
                        claim.getClaimant() == null ||
                        claim.getFoundReport() == null) {
                throw new IllegalArgumentException(
                        "Valid claim information is required."
                );
                }

                String title;
                String message;

                if (claim.getStatus() == ClaimStatus.APPROVED) {

                title = "Claim Approved";

                message = "Your claim for "
                        + claim.getFoundReport().getTitle()
                        + " has been approved.";

                } else if (claim.getStatus() == ClaimStatus.REJECTED) {

                title = "Claim Rejected";

                message = "Your claim for "
                        + claim.getFoundReport().getTitle()
                        + " has been rejected.";

                } else {

                throw new IllegalArgumentException(
                        "Claim must be approved or rejected."
                );
                }

                createNotification(
                        claim.getClaimant(),
                        title,
                        message,
                        NotificationType.CLAIM
                );
        }

        // =========================================
        // NOTIFY ABOUT RETURNED ITEM
        // =========================================

        public void notifyItemReturned(Claim claim) throws SQLException {

                if (claim == null
                        || claim.getStatus() != ClaimStatus.RETURNED
                        || claim.getFoundReport() == null || claim.getClaimant() == null) {

                throw new IllegalArgumentException(
                        "A returned claim is required."
                );
                }

                // Notify claimant
                createNotification(
                        claim.getClaimant(),
                        "Item Returned",
                        "Your claimed item "
                                + claim.getFoundReport().getTitle()
                                + " has been marked as returned.",
                        NotificationType.CLAIM
                );

                // Retrieve the full report to get its reporter
                ItemReport report = reportDAO.findById(
                        claim.getFoundReport().getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Associated found report not found."
                        )
                );

                // Notify the person who reported finding the item
                createNotification(
                        report.getReporter(),
                        "Item Successfully Returned",
                        "The item you reported, "
                                + report.getTitle()
                                + ", has been returned to its owner.",
                        NotificationType.REPORT
                );
        }

        // =========================================
        // GET USER NOTIFICATIONS
        // =========================================

        public List<Notification> getNotifications(User currentUser)
                throws SQLException {

                currentUser = validateUser(currentUser);

                return notificationDAO.findByRecipientId(
                        currentUser.getId()
                );
        }

        // =========================================
        // GET UNREAD NOTIFICATIONS
        // =========================================

        public List<Notification> getUnreadNotifications(User currentUser)
                throws SQLException {

                currentUser = validateUser(currentUser);

                return notificationDAO.findUnreadByRecipientId(
                        currentUser.getId()
                );
        }

        // =========================================
        // COUNT UNREAD NOTIFICATIONS
        // =========================================

        public int countUnread(User currentUser) throws SQLException {

                currentUser = validateUser(currentUser);

                return notificationDAO.countUnread(
                        currentUser.getId()
                );
        }

        // =========================================
        // MARK ONE AS READ
        // =========================================

        public boolean markAsRead(
                int notificationId,
                User currentUser) throws SQLException {

                currentUser = validateUser(currentUser);

                return notificationDAO.markAsRead(
                        notificationId,
                        currentUser.getId()
                );
        }

        // =========================================
        // MARK ALL AS READ
        // =========================================

        public int markAllAsRead(User currentUser) throws SQLException {

                currentUser = validateUser(currentUser);

                return notificationDAO.markAllAsRead(
                        currentUser.getId()
                );
        }

        // =========================================
        // DELETE NOTIFICATION
        // =========================================

        public boolean deleteNotification(
                int notificationId,
                User currentUser) throws SQLException {

                currentUser = validateUser(currentUser);

                return notificationDAO.delete(
                        notificationId,
                        currentUser.getId()
                );
        }

        // =========================================
        // VALIDATE USER
        // =========================================

        private User validateUser(User user) throws SQLException {

                if (user == null || user.getId() <= 0) {
                        throw new SecurityException(
                                "A valid authenticated user is required."
                        );
                }

                User databaseUser = userDAO.findById(user.getId())
                        .orElseThrow(() -> new SecurityException(
                                "User account does not exist."
                        ));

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

                return databaseUser;
        }

        private User validateRecipient(User user) throws SQLException {

                if (user == null || user.getId() <= 0) {
                        throw new IllegalArgumentException(
                                "A valid notification recipient is required."
                        );
                }

                User databaseUser = userDAO.findById(user.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Notification recipient does not exist."
                        ));

                if (!databaseUser.isActive()) {
                        throw new IllegalArgumentException(
                                "Cannot notify an inactive user."
                        );
                }

                // Always use the latest recipient information from the database.
                return databaseUser;
        }
}
