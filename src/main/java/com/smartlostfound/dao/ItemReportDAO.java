
package com.smartlostfound.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.Category;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;
import com.smartlostfound.model.enums.UserRole;
import java.security.SecureRandom;

public class ItemReportDAO {

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String CODE_CHARACTERS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    // =========================================
    // INSERT REPORT
    // =========================================

    public int insert(ItemReport report) throws SQLException {

        String sql = """
                INSERT INTO item_reports
                (reporter_id, category_id, report_type,
                title, description, color, brand,
                item_date, location, latitude, longitude,
                distinguishing_features, image_path, status,
                reference_code)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        if (report.getReferenceCode() == null
                || report.getReferenceCode().isBlank()) {
            report.setReferenceCode(generateReferenceCode());
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, report.getReporter().getId());
            statement.setInt(2, report.getCategory().getId());
            statement.setString(3, report.getReportType().name());
            statement.setString(4, report.getTitle());
            statement.setString(5, report.getDescription());
            statement.setString(6, report.getColor());
            statement.setString(7, report.getBrand());
            statement.setDate(8, Date.valueOf(report.getItemDate()));
            statement.setString(9, report.getLocation());

            if (report.getLatitude() != null) {
                statement.setDouble(10, report.getLatitude());
            } else {
                statement.setNull(10, java.sql.Types.DECIMAL);
            }

            if (report.getLongitude() != null) {
                statement.setDouble(11, report.getLongitude());
            } else {
                statement.setNull(11, java.sql.Types.DECIMAL);
            }

            statement.setString(12, report.getDistinguishingFeatures());
            statement.setString(13, report.getImagePath());
            statement.setString(14, report.getStatus().name());
            statement.setString(15, report.getReferenceCode());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    int id = keys.getInt(1);
                    report.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Creating report failed. No ID returned.");
    }

    // =========================================
    // FIND REPORT BY ID
    // =========================================

    public Optional<ItemReport> findById(int id) throws SQLException {

        String sql = getSelectQuery() + " WHERE r.id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapReport(result));
                }
            }
        }

        return Optional.empty();
    }

    // =========================================
    // FIND ALL REPORTS
    // =========================================

    public List<ItemReport> findAll() throws SQLException {

        String sql = getSelectQuery() + " ORDER BY r.created_at DESC";

        List<ItemReport> reports = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                reports.add(mapReport(result));
            }
        }

        return reports;
    }

    // =========================================
    // FIND REPORTS BY TYPE
    // =========================================

    public List<ItemReport> findByType(ReportType type)
            throws SQLException {

        String sql = getSelectQuery()
                + " WHERE r.report_type = ? ORDER BY r.created_at DESC";

        List<ItemReport> reports = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, type.name());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    reports.add(mapReport(result));
                }
            }
        }

        return reports;
    }

    // =========================================
    // FIND REPORTS BY REPORTER
    // =========================================

    public List<ItemReport> findByReporterId(int reporterId)
            throws SQLException {

        String sql = getSelectQuery()
                + " WHERE r.reporter_id = ? ORDER BY r.created_at DESC";

        List<ItemReport> reports = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reporterId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    reports.add(mapReport(result));
                }
            }
        }

        return reports;
    }

    // =========================================
    // UPDATE REPORT
    // =========================================

    public boolean update(ItemReport report) throws SQLException {

        String sql = """
                UPDATE item_reports
                SET reporter_id = ?,
                    category_id = ?,
                    report_type = ?,
                    title = ?,
                    description = ?,
                    color = ?,
                    brand = ?,
                    item_date = ?,
                    location = ?,
                    latitude = ?,
                    longitude = ?,
                    distinguishing_features = ?,
                    image_path = ?,
                    status = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, report.getReporter().getId());
            statement.setInt(2, report.getCategory().getId());
            statement.setString(3, report.getReportType().name());
            statement.setString(4, report.getTitle());
            statement.setString(5, report.getDescription());
            statement.setString(6, report.getColor());
            statement.setString(7, report.getBrand());
            statement.setDate(8, Date.valueOf(report.getItemDate()));
            statement.setString(9, report.getLocation());

            if (report.getLatitude() != null) {
                statement.setDouble(10, report.getLatitude());
            } else {
                statement.setNull(10, java.sql.Types.DECIMAL);
            }

            if (report.getLongitude() != null) {
                statement.setDouble(11, report.getLongitude());
            } else {
                statement.setNull(11, java.sql.Types.DECIMAL);
            }

            statement.setString(12, report.getDistinguishingFeatures());
            statement.setString(13, report.getImagePath());
            statement.setString(14, report.getStatus().name());
            statement.setInt(15, report.getId());

            return statement.executeUpdate() > 0;
        }
    }

    // =========================================
    // DELETE REPORT
    // =========================================

    
    public boolean delete(int id) throws SQLException {

        String deleteMatchesSql = """
                DELETE FROM match_results
                WHERE found_report_id = ?
                OR lost_report_id = ?
                """;

        String deleteReportSql =
                "DELETE FROM item_reports WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();

            try {
                connection.setAutoCommit(false);

                // First, delete matching records involving this report.
                try (PreparedStatement matchStatement =
                        connection.prepareStatement(deleteMatchesSql)) {

                    matchStatement.setInt(1, id);
                    matchStatement.setInt(2, id);
                    matchStatement.executeUpdate();
                }

                // Then delete the report itself.
                int deletedRows;

                try (PreparedStatement reportStatement =
                        connection.prepareStatement(deleteReportSql)) {

                    reportStatement.setInt(1, id);
                    deletedRows = reportStatement.executeUpdate();
                }

                connection.commit();

                return deletedRows > 0;

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }


    // =========================================
    // COMMON SELECT QUERY
    // =========================================

    private String getSelectQuery() {

        return """
                SELECT
                    r.*,

                    u.id AS reporter_id,
                    u.full_name AS reporter_full_name,
                    u.username AS reporter_username,
                    u.email AS reporter_email,
                    u.role AS reporter_role,
                    u.created_at AS reporter_created_at,
                    u.is_active AS reporter_is_active,

                    c.id AS category_id,
                    c.name AS category_name,
                    c.description AS category_description

                FROM item_reports r

                JOIN users u ON r.reporter_id = u.id
                JOIN categories c ON r.category_id = c.id
                """;
    }

    // =========================================
    // MAP RESULT SET TO REPORT OBJECT
    // =========================================

    private ItemReport mapReport(ResultSet result) throws SQLException {

        // Create the reporter
        User reporter = new User();

        reporter.setId(result.getInt("reporter_id"));
        reporter.setFullName(result.getString("reporter_full_name"));
        reporter.setUsername(result.getString("reporter_username"));
        reporter.setEmail(result.getString("reporter_email"));

        reporter.setRole(
                UserRole.valueOf(result.getString("reporter_role"))
        );

        Timestamp userTimestamp =
                result.getTimestamp("reporter_created_at");

        if (userTimestamp != null) {
            reporter.setCreatedAt(userTimestamp.toLocalDateTime());
        }

        reporter.setActive(
                result.getBoolean("reporter_is_active")
        );

        // Create the category
        Category category = new Category(
                result.getInt("category_id"),
                result.getString("category_name"),
                result.getString("category_description")
        );

        // Read report type
        ReportType type = ReportType.valueOf(
                result.getString("report_type")
        );

        // Create the correct report subclass
        ItemReport report;

        if (type == ReportType.LOST) {
            report = new LostReport();
        } else {
            report = new FoundReport();
        }

        // Fill common fields
        report.setId(result.getInt("id"));
        report.setReferenceCode(result.getString("reference_code"));
        report.setReporter(reporter);
        report.setCategory(category);
        report.setTitle(result.getString("title"));
        report.setDescription(result.getString("description"));
        report.setColor(result.getString("color"));
        report.setBrand(result.getString("brand"));

        Date itemDate = result.getDate("item_date");

        if (itemDate != null) {
            report.setItemDate(itemDate.toLocalDate());
        }

        report.setLocation(result.getString("location"));

        double latitude = result.getDouble("latitude");

        if (!result.wasNull()) {
            report.setLatitude(latitude);
        }

        double longitude = result.getDouble("longitude");

        if (!result.wasNull()) {
            report.setLongitude(longitude);
        }

        report.setDistinguishingFeatures(
                result.getString("distinguishing_features")
        );

        report.setImagePath(result.getString("image_path"));

        report.setStatus(
                ItemStatus.valueOf(result.getString("status"))
        );

        Timestamp reportTimestamp = result.getTimestamp("created_at");

        if (reportTimestamp != null) {
            report.setCreatedAt(reportTimestamp.toLocalDateTime());
        }

        return report;
    }

    private String generateReferenceCode() {
        StringBuilder code = new StringBuilder("SLF-");

        for (int i = 0; i < 10; i++) {
            int index = RANDOM.nextInt(CODE_CHARACTERS.length());
            code.append(CODE_CHARACTERS.charAt(index));
        }

        return code.toString();
    }
}
