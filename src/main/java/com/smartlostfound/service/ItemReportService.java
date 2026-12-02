
package com.smartlostfound.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.smartlostfound.dao.CategoryDAO;
import com.smartlostfound.dao.ItemReportDAO;
import com.smartlostfound.model.Category;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;
import com.smartlostfound.model.enums.UserRole;
import com.smartlostfound.dao.UserDAO;

public class ItemReportService {

        private final ItemReportDAO reportDAO;
        private final CategoryDAO categoryDAO;
        private final UserDAO userDAO;

        public ItemReportService() {
                this.reportDAO = new ItemReportDAO();
                this.categoryDAO = new CategoryDAO();
                this.userDAO = new UserDAO();
        }

        // =========================================
        // CREATE REPORT
        // =========================================

        public ItemReport createReport(
                ItemReport report,
                User currentUser) throws SQLException {

                validateUser(currentUser);

                validateReport(report);

                // Retrieve the real category from the database
                Category category = categoryDAO.findById(
                        report.getCategory().getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Selected category does not exist."
                        )
                );

                // Assign the authenticated user
                report.setReporter(currentUser);
                report.setCategory(category);

                // New reports always start with OPEN status
                report.setStatus(ItemStatus.OPEN);
                report.setCreatedAt(LocalDateTime.now());

                reportDAO.insert(report);

                removePasswordHash(report);
                return report;
        }

        // =========================================
        // FIND REPORT BY ID
        // =========================================

        public Optional<ItemReport> findById(int id)
                throws SQLException {

                Optional<ItemReport> result = reportDAO.findById(id);

                result.ifPresent(this::removePasswordHash);

                return result;
        }

        // =========================================
        // FIND ALL REPORTS
        // =========================================

        public List<ItemReport> findAll() throws SQLException {

                List<ItemReport> reports = reportDAO.findAll();

                reports.forEach(this::removePasswordHash);

                return reports;
        }

        // =========================================
        // FIND REPORTS BY TYPE
        // =========================================

        public List<ItemReport> findByType(ReportType type)
                throws SQLException {

                if (type == null) {
                throw new IllegalArgumentException(
                        "Report type is required."
                );
                }

                List<ItemReport> reports = reportDAO.findByType(type);

                reports.forEach(this::removePasswordHash);

                return reports;
        }

        // =========================================
        // DUPLICATE REPORT DETECTION
        // =========================================

        public List<DuplicateMatch> findPotentialDuplicates(
                ItemReport candidate) throws SQLException {

                if (candidate == null
                        || candidate.getReportType() == null
                        || candidate.getCategory() == null
                        || candidate.getItemDate() == null) {
                        return List.of();
                }

                List<ItemReport> existingReports =
                        reportDAO.findByType(candidate.getReportType());

                List<DuplicateMatch> matches = new ArrayList<>();

                for (ItemReport existing : existingReports) {

                        if (existing.getId() == candidate.getId()) {
                                continue;
                        }

                        if (existing.getCategory() == null
                                || existing.getCategory().getId()
                                        != candidate.getCategory().getId()) {
                                continue;
                        }

                        int score = calculateDuplicateScore(candidate, existing);

                        // A moderate threshold keeps this as a warning,
                        // not an automatic rejection.
                        if (score >= 60) {
                                removePasswordHash(existing);
                                matches.add(new DuplicateMatch(existing, score));
                        }
                }

                matches.sort(
                        Comparator.comparingInt(DuplicateMatch::getSimilarity)
                                .reversed()
                );

                return matches.size() > 5
                        ? new ArrayList<>(matches.subList(0, 5))
                        : matches;
        }

        private int calculateDuplicateScore(
                ItemReport candidate,
                ItemReport existing) {

                double titleScore = textSimilarity(
                        candidate.getTitle(), existing.getTitle()
                );

                double descriptionScore = textSimilarity(
                        candidate.getDescription(), existing.getDescription()
                );

                double locationScore = textSimilarity(
                        candidate.getLocation(), existing.getLocation()
                );

                long daysApart = Math.abs(
                        candidate.getItemDate().toEpochDay()
                                - existing.getItemDate().toEpochDay()
                );

                double dateScore = daysApart == 0 ? 100
                        : daysApart <= 2 ? 80
                        : daysApart <= 7 ? 55
                        : daysApart <= 14 ? 25
                        : 0;

                List<Double> detailScores = new ArrayList<>();

                addDetailScore(
                        detailScores, candidate.getColor(), existing.getColor()
                );
                addDetailScore(
                        detailScores, candidate.getBrand(), existing.getBrand()
                );
                addDetailScore(
                        detailScores,
                        candidate.getDistinguishingFeatures(),
                        existing.getDistinguishingFeatures()
                );

                double detailsScore = detailScores.isEmpty()
                        ? 50
                        : detailScores.stream()
                                .mapToDouble(Double::doubleValue)
                                .average()
                                .orElse(50);

                double total = titleScore * 0.35
                        + descriptionScore * 0.25
                        + locationScore * 0.15
                        + dateScore * 0.10
                        + detailsScore * 0.15;

                return (int) Math.round(total);
        }

        private void addDetailScore(
                List<Double> scores,
                String candidateValue,
                String existingValue) {

                if (candidateValue != null && !candidateValue.isBlank()
                        && existingValue != null && !existingValue.isBlank()) {
                        scores.add(textSimilarity(candidateValue, existingValue));
                }
        }

        private double textSimilarity(String first, String second) {

                String normalizedFirst = normalizeText(first);
                String normalizedSecond = normalizeText(second);

                if (normalizedFirst.isEmpty() || normalizedSecond.isEmpty()) {
                        return 0;
                }

                if (normalizedFirst.equals(normalizedSecond)) {
                        return 100;
                }

                if (normalizedFirst.contains(normalizedSecond)
                        || normalizedSecond.contains(normalizedFirst)) {
                        int shorter = Math.min(
                                normalizedFirst.length(), normalizedSecond.length()
                        );
                        int longer = Math.max(
                                normalizedFirst.length(), normalizedSecond.length()
                        );
                        return 65.0 + 35.0 * shorter / longer;
                }

                Set<String> firstWords = new HashSet<>(
                        List.of(normalizedFirst.split("\\s+"))
                );
                Set<String> secondWords = new HashSet<>(
                        List.of(normalizedSecond.split("\\s+"))
                );

                Set<String> intersection = new HashSet<>(firstWords);
                intersection.retainAll(secondWords);

                Set<String> union = new HashSet<>(firstWords);
                union.addAll(secondWords);

                return union.isEmpty()
                        ? 0
                        : 100.0 * intersection.size() / union.size();
        }

        private String normalizeText(String value) {

                if (value == null) {
                        return "";
                }

                return value.toLowerCase(Locale.ROOT)
                        .replaceAll("[^\\p{L}\\p{N}]+", " ")
                        .trim()
                        .replaceAll("\\s+", " ");
        }

        public static final class DuplicateMatch {

                private final ItemReport report;
                private final int similarity;

                public DuplicateMatch(ItemReport report, int similarity) {
                        this.report = report;
                        this.similarity = similarity;
                }

                public ItemReport getReport() {
                        return report;
                }

                public int getSimilarity() {
                        return similarity;
                }
        }

        // =========================================
        // FIND REPORTS BY USER
        // =========================================

        public List<ItemReport> findByReporter(
                int reporterId,
                User currentUser) throws SQLException {

                validateUser(currentUser);

                if (currentUser.getId() != reporterId
                        && !isAdmin(currentUser)) {

                throw new SecurityException(
                        "You cannot access another user's reports."
                );
                }

                List<ItemReport> reports =
                        reportDAO.findByReporterId(reporterId);

                reports.forEach(this::removePasswordHash);

                return reports;
        }

        // =========================================
        // SEARCH AND FILTER REPORTS
        // =========================================

        public List<ItemReport> searchReports(
                String keyword,
                ReportType type,
                Integer categoryId,
                ItemStatus status) throws SQLException {

                List<ItemReport> reports = type == null
                        ? reportDAO.findAll()
                        : reportDAO.findByType(type);

                List<ItemReport> filteredReports = new ArrayList<>();

                String searchText = keyword == null
                        ? ""
                        : keyword.trim().toLowerCase();

                for (ItemReport report : reports) {

                // Keyword filter
                boolean matchesKeyword = searchText.isEmpty()
                        || contains(report.getTitle(), searchText)
                        || contains(report.getDescription(), searchText)
                        || contains(report.getLocation(), searchText)
                        || contains(report.getColor(), searchText)
                        || contains(report.getBrand(), searchText)
                        || contains(
                                report.getDistinguishingFeatures(),
                                searchText
                        )
                        || contains(
                                report.getCategory().getName(),
                                searchText
                        );

                // Category filter
                boolean matchesCategory = categoryId == null
                        || report.getCategory().getId() == categoryId;

                // Status filter
                boolean matchesStatus = status == null
                        || report.getStatus() == status;

                if (matchesKeyword && matchesCategory && matchesStatus) {

                        removePasswordHash(report);
                        filteredReports.add(report);
                }
                }

                return filteredReports;
        }

        // =========================================
        // UPDATE REPORT DETAILS
        // =========================================

        public ItemReport updateReport(
                int reportId,
                ItemReport updatedReport,
                User currentUser) throws SQLException {

                validateUser(currentUser);
                validateReport(updatedReport);

                ItemReport existingReport = reportDAO.findById(reportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Report not found."
                                )
                        );

                // Check ownership
                if (!canManageReport(existingReport, currentUser)) {
                throw new SecurityException(
                        "You cannot edit this report."
                );
                }

                // Prevent changing LOST into FOUND or vice versa
                if (existingReport.getReportType()
                        != updatedReport.getReportType()) {

                throw new IllegalArgumentException(
                        "Report type cannot be changed."
                );
                }

                // Verify category
                Category category = categoryDAO.findById(
                        updatedReport.getCategory().getId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Selected category does not exist."
                        )
                );

                // Update only editable fields
                existingReport.setTitle(updatedReport.getTitle().trim());
                existingReport.setDescription(
                        updatedReport.getDescription().trim()
                );
                existingReport.setCategory(category);
                existingReport.setColor(updatedReport.getColor());
                existingReport.setBrand(updatedReport.getBrand());
                existingReport.setItemDate(updatedReport.getItemDate());
                existingReport.setLocation(updatedReport.getLocation().trim());

                existingReport.setDistinguishingFeatures(
                        updatedReport.getDistinguishingFeatures()
                );

                existingReport.setImagePath(updatedReport.getImagePath());

                // Preserve original reporter, status and creation date
                reportDAO.update(existingReport);

                removePasswordHash(existingReport);

                return existingReport;
        }

        // =========================================
        // DELETE REPORT
        // =========================================

        public boolean deleteReport(
                int reportId,
                User currentUser) throws SQLException {

                validateUser(currentUser);

                ItemReport report = reportDAO.findById(reportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Report not found."
                                )
                        );

                if (!canManageReport(report, currentUser)) {
                throw new SecurityException(
                        "You cannot delete this report."
                );
                }

                return reportDAO.delete(reportId);
        }

        // =========================================
        // VALIDATE REPORT
        // =========================================

        private void validateReport(ItemReport report) {

                if (report == null) {
                throw new IllegalArgumentException(
                        "Report cannot be empty."
                );
                }

                if (report.getTitle() == null
                        || report.getTitle().isBlank()
                        || report.getTitle().trim().length() > 150) {

                throw new IllegalArgumentException(
                        "Title is required and must not exceed 150 characters."
                );
                }

                if (report.getDescription() == null
                        || report.getDescription().isBlank()) {

                throw new IllegalArgumentException(
                        "Description is required."
                );
                }

                if (report.getCategory() == null
                        || report.getCategory().getId() <= 0) {

                throw new IllegalArgumentException(
                        "Please select a valid category."
                );
                }

                if (report.getItemDate() == null
                        || report.getItemDate().isAfter(LocalDate.now())) {

                throw new IllegalArgumentException(
                        "Please enter a valid item date."
                );
                }

                if (report.getLocation() == null
                        || report.getLocation().isBlank()
                        || report.getLocation().trim().length() > 255) {

                throw new IllegalArgumentException(
                        "A valid location is required."
                );
                }

                if (report.getColor() != null
                        && report.getColor().length() > 50) {

                throw new IllegalArgumentException(
                        "Color must not exceed 50 characters."
                );
                }

                if (report.getBrand() != null
                        && report.getBrand().length() > 100) {

                throw new IllegalArgumentException(
                        "Brand must not exceed 100 characters."
                );
                }

                if (report.getImagePath() != null
                        && report.getImagePath().length() > 500) {

                throw new IllegalArgumentException(
                        "Image path is too long."
                );
                }

                if (report.getReportType() == null) {
                throw new IllegalArgumentException(
                        "Report type is required."
                );
                }
        }

        // =========================================
        // USER VALIDATION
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

                // Verify account status
                if (!databaseUser.isActive()) {
                        throw new SecurityException(
                                "Your account has been deactivated."
                        );
                }

                // Verify that the user's role has not changed
                if (databaseUser.getRole() != user.getRole()) {
                        throw new SecurityException(
                                "Your account permissions have changed. Please log in again."
                        );
                }
        }

        // =========================================
        // PERMISSION CHECKS
        // =========================================

        private boolean canManageReport(
                        ItemReport report,
                        User currentUser) {

                if (report == null || report.getReporter() == null) {
                        return false;
                }

                return isAdmin(currentUser)
                        || report.getReporter().getId() == currentUser.getId();
        }

        private boolean isAdmin(User user) {

                return user.getRole() == UserRole.ADMIN;
        }

        // =========================================
        // STRING SEARCH HELPER
        // =========================================

        private boolean contains(String value, String keyword) {

                return value != null
                        && value.toLowerCase().contains(keyword);
        }

        // =========================================
        // REMOVE PASSWORD HASH
        // =========================================

        private void removePasswordHash(ItemReport report) {

                if (report.getReporter() != null) {
                report.getReporter().setPasswordHash(null);
                }
        }
}
