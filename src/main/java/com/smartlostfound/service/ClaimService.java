
package com.smartlostfound.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.dao.ClaimDAO;
import com.smartlostfound.dao.ItemReportDAO;
import com.smartlostfound.model.Claim;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ClaimStatus;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;
import com.smartlostfound.model.enums.UserRole;
import com.smartlostfound.dao.UserDAO;

public class ClaimService {

        private final ClaimDAO claimDAO;
        private final ItemReportDAO reportDAO;
        private final UserDAO userDAO;
        private final NotificationService notificationService;

        public ClaimService() {

                this.claimDAO = new ClaimDAO();
                this.reportDAO = new ItemReportDAO();
                this.userDAO = new UserDAO();
                this.notificationService = new NotificationService();
        }

        // =========================================
        // SUBMIT CLAIM
        // =========================================

        public Claim submitClaim(
                int foundReportId,
                String evidenceDescription,
                String evidenceFilePath,
                User currentUser) throws SQLException {

                validateUser(currentUser);

                if (evidenceDescription == null
                        || evidenceDescription.isBlank()
                        || evidenceDescription.trim().length() < 10) {

                throw new IllegalArgumentException(
                        "Please provide sufficient ownership evidence."
                );
                }

                // Retrieve the report
                ItemReport report = reportDAO.findById(foundReportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Found item does not exist."
                                )
                        );

                // Ensure it is actually a found report
                if (report.getReportType() != ReportType.FOUND) {
                throw new IllegalArgumentException(
                        "You can only claim found items."
                );
                }

                // Prevent users from claiming their own reports
                if (report.getReporter().getId() == currentUser.getId()) {
                throw new IllegalArgumentException(
                        "You cannot claim an item you reported yourself."
                );
                }

                // Prevent claims on unavailable reports
                if (report.getStatus() == ItemStatus.RETURNED
                        || report.getStatus() == ItemStatus.CLOSED) {

                throw new IllegalArgumentException(
                        "This item is no longer available for claims."
                );
                }

                // Prevent duplicate active claims by the same user
                List<Claim> existingClaims =
                        claimDAO.findByFoundReportId(foundReportId);

                boolean alreadyClaimed = existingClaims.stream()
                        .anyMatch(claim ->
                                claim.getClaimant().getId() == currentUser.getId()
                                && claim.getStatus() != ClaimStatus.REJECTED
                        );

                if (alreadyClaimed) {
                throw new IllegalArgumentException(
                        "You already have an active claim for this item."
                );
                }

                // Create the claim
                FoundReport foundReport = (FoundReport) report;

                Claim claim = new Claim();

                claim.setFoundReport(foundReport);
                claim.setClaimant(currentUser);
                claim.setEvidenceDescription(evidenceDescription.trim());
                claim.setEvidenceFilePath(evidenceFilePath);
                claim.setStatus(ClaimStatus.PENDING);
                claim.setSubmittedAt(LocalDateTime.now());

                claimDAO.insert(claim);

                // Notify the person who reported the found item
                sendNotificationSafely(
                        () -> notificationService.notifyClaimSubmitted(claim)
                );

                return claim;
        }

        // =========================================
        // FIND CLAIM BY ID
        // =========================================

        public Optional<Claim> findById(
                int claimId,
                User currentUser) throws SQLException {

                validateUser(currentUser);

                Optional<Claim> result = claimDAO.findById(claimId);

                if (result.isEmpty()) {
                return Optional.empty();
                }

                Claim claim = result.get();

                boolean isClaimant =
                        claim.getClaimant().getId() == currentUser.getId();

                ItemReport report = reportDAO.findById(
                        claim.getFoundReport().getId()
                ).orElseThrow(() ->
                        new IllegalStateException(
                                "Associated found report does not exist."
                        )
                );

                boolean isReportOwner =
                        report.getReporter().getId() == currentUser.getId();

                if (!isAdmin(currentUser)
                        && !isClaimant
                        && !isReportOwner) {

                throw new SecurityException(
                        "You are not allowed to view this claim."
                );
                }

                return result;
        }

        // =========================================
        // FIND CLAIMS BY USER
        // =========================================

        public List<Claim> findByClaimant(
                int claimantId,
                User currentUser) throws SQLException {

                validateUser(currentUser);

                if (currentUser.getId() != claimantId
                        && !isAdmin(currentUser)) {

                throw new SecurityException(
                        "You cannot view another user's claims."
                );
                }

                return claimDAO.findByClaimantId(claimantId);
        }

        // =========================================
        // FIND CLAIMS FOR A FOUND REPORT
        // =========================================

        public List<Claim> findByFoundReport(
                int reportId,
                User currentUser) throws SQLException {

                validateUser(currentUser);

                ItemReport report = reportDAO.findById(reportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Report not found."
                                )
                        );

                if (report.getReportType() != ReportType.FOUND) {
                throw new IllegalArgumentException(
                        "Claims are only associated with found reports."
                );
                }

                boolean isOwner =
                        report.getReporter().getId() == currentUser.getId();

                if (!isAdmin(currentUser) && !isOwner) {
                throw new SecurityException(
                        "You cannot view claims for this report."
                );
                }

                return claimDAO.findByFoundReportId(reportId);
        }

        // =========================================
        // START CLAIM REVIEW
        // =========================================

        public boolean startReview(
                int claimId,
                User administrator) throws SQLException {

                validateAdmin(administrator);

                Claim claim = claimDAO.findById(claimId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Claim not found."
                                )
                        );

                validateNoConflictOfInterest(claim, administrator);

                if (claim.getStatus() != ClaimStatus.PENDING) {
                throw new IllegalArgumentException(
                        "Only pending claims can enter review."
                );
                }

                if (claim.getClaimant().getId() == administrator.getId()) {
                throw new SecurityException(
                        "You cannot review your own claim."
                );
                }

                boolean updated = claimDAO.updateStatus(
                        claimId,
                        ClaimStatus.UNDER_REVIEW,
                        administrator.getId(),
                        "Claim review started."
                );

                if (updated) {

                sendNotificationSafely(
                        () -> notificationService.notifyClaimUnderReview(claim)
                );
                }

                return updated;
        }

        // =========================================
        // APPROVE OR REJECT CLAIM
        // =========================================

        public boolean reviewClaim(
                int claimId,
                ClaimStatus decision,
                String reason,
                User administrator) throws SQLException {

                validateAdmin(administrator);

                if (decision != ClaimStatus.APPROVED
                        && decision != ClaimStatus.REJECTED) {

                throw new IllegalArgumentException(
                        "Decision must be APPROVED or REJECTED."
                );
                }

                if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException(
                        "Please provide a reason for the decision."
                );
                }

                Claim claim = claimDAO.findById(claimId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Claim not found."
                                )
                        );

                validateNoConflictOfInterest(claim, administrator);

                if (claim.getStatus() != ClaimStatus.UNDER_REVIEW) {
                throw new IllegalArgumentException(
                        "Only claims under review can be approved or rejected."
                );
                }

                if (claim.getClaimant().getId() == administrator.getId()) {
                throw new SecurityException(
                        "You cannot review your own claim."
                );
                }

                boolean updated = claimDAO.updateStatus(
                        claimId,
                        decision,
                        administrator.getId(),
                        reason.trim()
                );

                if (updated) {

                claim.setStatus(decision);

                sendNotificationSafely(
                        () -> notificationService.notifyClaimDecision(claim)
                );
                }

                return updated;
        }

        // =========================================
        // MARK ITEM AS RETURNED
        // =========================================

        public boolean markAsReturned(
                int claimId,
                User administrator) throws SQLException {

                validateAdmin(administrator);

                Claim claim = claimDAO.findById(claimId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Claim not found."
                                )
                        );

                validateNoConflictOfInterest(claim, administrator);

                if (claim.getStatus() != ClaimStatus.APPROVED) {
                throw new IllegalArgumentException(
                        "Only approved claims can be marked as returned."
                );
                }

                boolean updated = claimDAO.updateStatus(
                        claimId,
                        ClaimStatus.RETURNED,
                        administrator.getId(),
                        "Item successfully returned to its owner."
                );

                if (updated) {

                claim.setStatus(ClaimStatus.RETURNED);

                sendNotificationSafely(
                        () -> notificationService.notifyItemReturned(claim)
                );
                }

                return updated;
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

                // Retrieve the latest user information from the database
                User databaseUser = userDAO.findById(user.getId())
                        .orElseThrow(() -> new SecurityException(
                                "User account does not exist."
                        ));

                // Check whether the account is still active
                if (!databaseUser.isActive()) {
                        throw new SecurityException(
                                "Your account has been deactivated."
                        );
                }

                // Detect changes to the user's role
                if (databaseUser.getRole() != user.getRole()) {
                        throw new SecurityException(
                                "Your account permissions have changed. Please log in again."
                        );
                }
        }

        // =========================================
        // VALIDATE ADMINISTRATOR
        // =========================================

        private void validateAdmin(User user) throws SQLException {

                validateUser(user);

                if (!isAdmin(user)) {
                throw new SecurityException(
                        "Administrator permission is required."
                );
                }
        }

        private boolean isAdmin(User user) {

                return user.getRole() == UserRole.ADMIN;
        }

        private void sendNotificationSafely(RunnableWithSQLException action) {

                try {

                        action.run();

                } catch (SQLException e) {

                        System.err.println(
                                "Claim operation succeeded, but notification could not be sent:"
                        );

                        e.printStackTrace();
                }
        }

        @FunctionalInterface
        private interface RunnableWithSQLException {
                void run() throws SQLException;
        }

        public List<Claim> findAllClaims(User currentUser)
                        throws SQLException {

                validateAdmin(currentUser);

                return claimDAO.findAll();
        }

        private void validateNoConflictOfInterest(
                        Claim claim,
                        User administrator
                ) throws SQLException {

                ItemReport report = reportDAO.findById(
                        claim.getFoundReport().getId()
                ).orElseThrow(() -> new IllegalStateException(
                        "Associated found report does not exist."
                ));

                if (report.getReporter().getId() == administrator.getId()) {
                        throw new SecurityException(
                                "You cannot review claims involving an item you reported."
                        );
                }
        }


}
