
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.Claim;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ClaimStatus;

public class ClaimDAO {

    // =========================================
    // INSERT CLAIM
    // =========================================

    
    public int insert(Claim claim) throws SQLException {

        String insertSql = """
                INSERT INTO claims
                (found_report_id, claimant_id,
                evidence_description, evidence_file_path, status)
                SELECT id, ?, ?, ?, ?
                FROM item_reports
                WHERE id = ? AND report_type = 'FOUND'
                """;

        String historySql = """
                INSERT INTO claim_status_history
                (claim_id, old_status, new_status, changed_by, reason)
                VALUES (?, NULL, 'PENDING', ?, ?)
                """;

        String lockReportSql = """
                SELECT status
                FROM item_reports
                WHERE id = ? AND report_type = 'FOUND'
                FOR UPDATE
                """;

        String updateReportSql = """
                UPDATE item_reports
                SET status = 'CLAIM_PENDING'
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // 1. Lock and validate the found report
                try (PreparedStatement statement =
                            connection.prepareStatement(lockReportSql)) {

                    statement.setInt(1, claim.getFoundReport().getId());

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Found report does not exist."
                            );
                        }

                        String status = result.getString("status");

                        if ("RETURNED".equals(status)
                                || "CLOSED".equals(status)) {

                            throw new SQLException(
                                    "This item is no longer available for claims."
                            );
                        }
                    }
                }

                // 2. Insert the claim
                try (PreparedStatement statement =
                            connection.prepareStatement(
                                    insertSql,
                                    Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(
                            1, claim.getClaimant().getId()
                    );

                    statement.setString(
                            2, claim.getEvidenceDescription()
                    );

                    statement.setString(
                            3, claim.getEvidenceFilePath()
                    );

                    statement.setString(
                            4, claim.getStatus().name()
                    );

                    statement.setInt(
                            5, claim.getFoundReport().getId()
                    );

                    if (statement.executeUpdate() == 0) {
                        throw new SQLException(
                                "Claim could not be created."
                        );
                    }

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Creating claim failed. No ID returned."
                            );
                        }

                        claim.setId(keys.getInt(1));
                    }
                }

                // 3. Record initial PENDING status
                try (PreparedStatement statement =
                            connection.prepareStatement(historySql)) {

                    statement.setInt(1, claim.getId());

                    statement.setInt(
                            2, claim.getClaimant().getId()
                    );

                    statement.setString(
                            3, "Claim submitted."
                    );

                    statement.executeUpdate();
                }

                // 4. Update the found report
                try (PreparedStatement statement =
                            connection.prepareStatement(updateReportSql)) {

                    statement.setInt(
                            1, claim.getFoundReport().getId()
                    );

                    statement.executeUpdate();
                }

                connection.commit();

                return claim.getId();

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }


    // =========================================
    // FIND CLAIM BY ID
    // =========================================

    public Optional<Claim> findById(int id) throws SQLException {

        String sql = getSelectQuery() + " WHERE c.id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapClaim(result));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // FIND CLAIMS BY CLAIMANT
    // =========================================

    public List<Claim> findByClaimantId(int claimantId)
            throws SQLException {

        String sql = getSelectQuery()
                + " WHERE c.claimant_id = ? ORDER BY c.submitted_at DESC";

        List<Claim> claims = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, claimantId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    claims.add(mapClaim(result));
                }
            }
        }

        return claims;
    }

    // =========================================
    // FIND CLAIMS BY FOUND REPORT
    // =========================================

    public List<Claim> findByFoundReportId(int reportId)
            throws SQLException {

        String sql = getSelectQuery()
                + " WHERE c.found_report_id = ? ORDER BY c.submitted_at DESC";

        List<Claim> claims = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reportId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    claims.add(mapClaim(result));
                }
            }
        }

        return claims;
    }

    // =========================================
    // UPDATE CLAIM STATUS + HISTORY
    // =========================================

    
    public boolean updateStatus(
            int claimId,
            ClaimStatus newStatus,
            int reviewerId,
            String reason) throws SQLException {

        String selectSql = """
                SELECT found_report_id, status
                FROM claims
                WHERE id = ?
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE claims
                SET status = ?,
                    reviewer_id = ?,
                    review_reason = ?,
                    reviewed_at = CASE
                        WHEN ? IN ('APPROVED', 'REJECTED')
                        THEN CURRENT_TIMESTAMP
                        ELSE reviewed_at
                    END,
                    returned_at = CASE
                        WHEN ? = 'RETURNED'
                        THEN CURRENT_TIMESTAMP
                        ELSE returned_at
                    END
                WHERE id = ?
                """;

        String historySql = """
                INSERT INTO claim_status_history
                (claim_id, old_status, new_status, changed_by, reason)
                VALUES (?, ?, ?, ?, ?)
                """;

        String updateReportSql = """
                UPDATE item_reports
                SET status = ?
                WHERE id = ?
                """;

        String countActiveClaimsSql = """
                SELECT COUNT(*) AS active_count
                FROM claims
                WHERE found_report_id = ?
                AND status IN ('PENDING', 'UNDER_REVIEW', 'APPROVED')
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int foundReportId;
                String oldStatus;

                // 1. Lock the claim and retrieve its current status
                try (PreparedStatement statement =
                            connection.prepareStatement(selectSql)) {

                    statement.setInt(1, claimId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }

                        foundReportId = result.getInt("found_report_id");
                        oldStatus = result.getString("status");
                    }
                }

                // 2. Update the claim
                try (PreparedStatement statement =
                            connection.prepareStatement(updateSql)) {

                    statement.setString(1, newStatus.name());
                    statement.setInt(2, reviewerId);
                    statement.setString(3, reason);

                    statement.setString(4, newStatus.name());
                    statement.setString(5, newStatus.name());

                    statement.setInt(6, claimId);

                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                // 3. Record status history
                try (PreparedStatement statement =
                            connection.prepareStatement(historySql)) {

                    statement.setInt(1, claimId);
                    statement.setString(2, oldStatus);
                    statement.setString(3, newStatus.name());
                    statement.setInt(4, reviewerId);
                    statement.setString(5, reason);

                    statement.executeUpdate();
                }

                // 4. Update the found report when necessary
                if (newStatus == ClaimStatus.RETURNED) {

                    try (PreparedStatement statement =
                                connection.prepareStatement(updateReportSql)) {

                        statement.setString(1, "RETURNED");
                        statement.setInt(2, foundReportId);

                        statement.executeUpdate();
                    }

                } else if (newStatus == ClaimStatus.REJECTED) {

                    int activeClaims;

                    try (PreparedStatement statement =
                                connection.prepareStatement(
                                        countActiveClaimsSql)) {

                        statement.setInt(1, foundReportId);

                        try (ResultSet result = statement.executeQuery()) {

                            result.next();
                            activeClaims = result.getInt("active_count");
                        }
                    }

                    // Reopen the item only when no active claims remain
                    if (activeClaims == 0) {

                        try (PreparedStatement statement =
                                    connection.prepareStatement(updateReportSql)) {

                            statement.setString(1, "OPEN");
                            statement.setInt(2, foundReportId);

                            statement.executeUpdate();
                        }
                    }
                }

                connection.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(true);
            }
        }
    }


    // =========================================
    // COMMON SELECT QUERY
    // =========================================

    private String getSelectQuery() {

        return """
                SELECT
                    c.*,

                    r.title AS found_title,
                    r.location AS found_location,
                    r.status AS found_status,

                    claimant.id AS claimant_id,
                    claimant.full_name AS claimant_name,
                    claimant.username AS claimant_username,
                    claimant.email AS claimant_email,

                    reviewer.id AS reviewer_id,
                    reviewer.full_name AS reviewer_name,

                    cat.id AS category_id,
                    cat.name AS category_name,
                    cat.description AS category_description

                FROM claims c

                JOIN item_reports r
                    ON c.found_report_id = r.id

                JOIN users claimant
                    ON c.claimant_id = claimant.id

                LEFT JOIN users reviewer
                    ON c.reviewer_id = reviewer.id

                JOIN categories cat
                    ON r.category_id = cat.id
                """;
    }

    // =========================================
    // MAP RESULT SET TO CLAIM
    // =========================================

    private Claim mapClaim(ResultSet result) throws SQLException {

        Claim claim = new Claim();

        claim.setId(result.getInt("id"));

        // Found report (basic information)
        FoundReport foundReport = new FoundReport();

        foundReport.setId(result.getInt("found_report_id"));
        foundReport.setTitle(result.getString("found_title"));
        foundReport.setLocation(result.getString("found_location"));

        foundReport.setStatus(
                com.smartlostfound.model.enums.ItemStatus.valueOf(
                        result.getString("found_status")
                )
        );

        foundReport.setCategory(
                new com.smartlostfound.model.Category(
                        result.getInt("category_id"),
                        result.getString("category_name"),
                        result.getString("category_description")
                )
        );

        claim.setFoundReport(foundReport);

        // Claimant
        User claimant = new User();

        claimant.setId(result.getInt("claimant_id"));
        claimant.setFullName(result.getString("claimant_name"));
        claimant.setUsername(result.getString("claimant_username"));
        claimant.setEmail(result.getString("claimant_email"));

        claim.setClaimant(claimant);

        // Evidence
        claim.setEvidenceDescription(
                result.getString("evidence_description")
        );

        claim.setEvidenceFilePath(
                result.getString("evidence_file_path")
        );

        // Status
        claim.setStatus(
                ClaimStatus.valueOf(result.getString("status"))
        );

        // Reviewer
        int reviewerId = result.getInt("reviewer_id");

        if (!result.wasNull()) {

            User reviewer = new User();

            reviewer.setId(reviewerId);
            reviewer.setFullName(result.getString("reviewer_name"));

            claim.setReviewer(reviewer);
        }

        claim.setReviewReason(result.getString("review_reason"));

        // Timestamps
        Timestamp submitted = result.getTimestamp("submitted_at");
        Timestamp reviewed = result.getTimestamp("reviewed_at");
        Timestamp returned = result.getTimestamp("returned_at");

        if (submitted != null) {
            claim.setSubmittedAt(submitted.toLocalDateTime());
        }

        if (reviewed != null) {
            claim.setReviewedAt(reviewed.toLocalDateTime());
        }

        if (returned != null) {
            claim.setReturnedAt(returned.toLocalDateTime());
        }

        return claim;
    }

    public List<Claim> findAll() throws SQLException {
        String sql = getSelectQuery() + " ORDER BY c.submitted_at DESC";

        List<Claim> claims = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                claims.add(mapClaim(resultSet));
            }
        }

        return claims;
    }
}
