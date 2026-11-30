
package com.smartlostfound.service;

import com.smartlostfound.dao.ItemReportDAO;
import com.smartlostfound.dao.MatchResultDAO;
import com.smartlostfound.model.Category;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.MatchResult;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;
import com.smartlostfound.model.enums.UserRole;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import com.smartlostfound.dao.UserDAO;

public class MatchingService {

        private final ItemReportDAO itemReportDAO;
        private final MatchResultDAO matchResultDAO;
        private final NotificationService notificationService;
        private final UserDAO userDAO;
        private final ImageSimilarityService imageSimilarityService;

        private static final double CATEGORY_WEIGHT = 30;
        private static final double DESCRIPTION_WEIGHT = 20;
        private static final double COLOR_BRAND_WEIGHT = 15;
        private static final double DATE_WEIGHT = 15;
        private static final double LOCATION_WEIGHT = 10;
        private static final double IMAGE_WEIGHT = 10;

        private static final int MAX_DATE_DIFFERENCE = 30;
        private static final int MAX_RESULTS = 10;
        private static final double NOTIFICATION_THRESHOLD = 65;

        private static final Set<String> STOP_WORDS = Set.of(
                "a", "an", "the", "and", "or", "of", "in", "on",
                "at", "to", "with", "for", "is", "it", "this",
                "that", "my", "was", "were"
        );

        public MatchingService() {
                this.itemReportDAO = new ItemReportDAO();
                this.matchResultDAO = new MatchResultDAO();
                this.notificationService = new NotificationService();
                this.userDAO = new UserDAO();
                this.imageSimilarityService = new ImageSimilarityService();
        }

        public List<MatchResult> findMatchesForLostReport(
                int lostReportId,
                User currentUser
        ) throws SQLException {

                validateUser(currentUser);

                ItemReport report = itemReportDAO.findById(lostReportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Lost report not found."));

                if (!(report instanceof LostReport lostReport)) {
                throw new IllegalArgumentException(
                        "The selected report is not a lost report."
                );
                }

                validateReportAccess(lostReport, currentUser);

                List<ItemReport> foundReports =
                        itemReportDAO.findByType(ReportType.FOUND);

                return calculateMatches(lostReport, foundReports);
        }

        public List<MatchResult> findMatchesForFoundReport(
                int foundReportId,
                User currentUser
        ) throws SQLException {

                validateUser(currentUser);

                ItemReport report = itemReportDAO.findById(foundReportId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Found report not found."));

                if (!(report instanceof FoundReport foundReport)) {
                throw new IllegalArgumentException(
                        "The selected report is not a found report."
                );
                }

                validateReportAccess(foundReport, currentUser);

                List<ItemReport> lostReports =
                        itemReportDAO.findByType(ReportType.LOST);

                return calculateMatches(foundReport, lostReports);
        }

        private List<MatchResult> calculateMatches(
                ItemReport target,
                List<ItemReport> candidates
        ) throws SQLException {

                List<MatchResult> results = new ArrayList<>();

                for (ItemReport candidate : candidates) {

                if (target.getId() == candidate.getId()) {
                        continue;
                }

                if (candidate.getStatus() == null
                        || candidate.getStatus() == ItemStatus.RETURNED
                        || candidate.getStatus() == ItemStatus.CLOSED) {
                        continue;
                }

                MatchResult result = compareReports(target, candidate);

                // Check whether this pair already exists in the database.
                boolean isNewMatch = matchResultDAO.findByPair(
                        result.getLostReport().getId(),
                        result.getFoundReport().getId()
                ).isEmpty();

                // Save the match or update its existing score.
                matchResultDAO.saveOrUpdate(result);

                // Notify users only for newly discovered strong matches.
                if (isNewMatch
                        && result.getTotalScore() >= NOTIFICATION_THRESHOLD) {

                        notificationService.notifyPossibleMatch(
                                result.getLostReport(),
                                result.getFoundReport(),
                                result.getTotalScore()
                        );
                }

                results.add(result);
                }

                results.sort(
                        Comparator.comparingDouble(MatchResult::getTotalScore)
                                .reversed()
                );

                if (results.size() > MAX_RESULTS) {
                return new ArrayList<>(results.subList(0, MAX_RESULTS));
                }

                return results;
        }

        private MatchResult compareReports(
                ItemReport first,
                ItemReport second
        ) {

                Map<String, Double> rawScores = new LinkedHashMap<>();
                Map<String, Double> weights = new LinkedHashMap<>();

                rawScores.put("Category", compareCategories(
                        first.getCategory(),
                        second.getCategory()
                ));
                weights.put("Category", CATEGORY_WEIGHT);

                rawScores.put("Description", compareDescriptions(first, second));
                weights.put("Description", DESCRIPTION_WEIGHT);

                Double colorScore = compareOptionalText(
                        first.getColor(),
                        second.getColor()
                );

                Double brandScore = compareOptionalText(
                        first.getBrand(),
                        second.getBrand()
                );

                if (colorScore != null || brandScore != null) {

                double combinedScore;

                if (colorScore != null && brandScore != null) {
                        combinedScore = (colorScore + brandScore) / 2;
                } else {
                        combinedScore = colorScore != null
                                ? colorScore
                                : brandScore;
                }

                rawScores.put("Color and Brand", combinedScore);
                weights.put("Color and Brand", COLOR_BRAND_WEIGHT);
                }

                rawScores.put("Date", compareDates(
                        first.getItemDate(),
                        second.getItemDate()
                ));
                weights.put("Date", DATE_WEIGHT);

                rawScores.put("Location", textSimilarity(
                        first.getLocation(),
                        second.getLocation()
                ));
                weights.put("Location", LOCATION_WEIGHT);

                // Compare report photos when both are available.
                Double imageScore = imageSimilarityService.calculateSimilarity(
                        first.getImagePath(),
                        second.getImagePath()
                );

                if (imageScore != null) {
                rawScores.put("Image", imageScore);
                weights.put("Image", IMAGE_WEIGHT);
                }

                double totalWeight = weights.values()
                        .stream()
                        .mapToDouble(Double::doubleValue)
                        .sum();

                Map<String, Double> breakdown = new LinkedHashMap<>();
                double totalScore = 0;

                for (String factor : rawScores.keySet()) {

                double contribution =
                        rawScores.get(factor) * weights.get(factor)
                                / totalWeight;

                breakdown.put(factor, round(contribution));
                totalScore += contribution;
                }

                totalScore = round(totalScore);

                String explanation = buildExplanation(
                        rawScores,
                        breakdown,
                        totalScore
                );

                LostReport lostReport = first instanceof LostReport
                        ? (LostReport) first
                        : (LostReport) second;

                FoundReport foundReport = first instanceof FoundReport
                        ? (FoundReport) first
                        : (FoundReport) second;

                MatchResult result = new MatchResult();

                result.setLostReport(lostReport);
                result.setFoundReport(foundReport);
                result.setTotalScore(totalScore);
                result.setScoreBreakdown(breakdown);
                result.setExplanation(explanation);
                result.setCreatedAt(LocalDateTime.now());

                return result;
        }

        private double compareCategories(
                Category first,
                Category second
        ) {

                if (first == null || second == null) {
                return 0;
                }

                return first.getId() == second.getId() ? 100 : 0;
        }

        private double compareDescriptions(
                ItemReport first,
                ItemReport second
        ) {

                String firstText =
                        safeText(first.getDescription()) + " "
                                + safeText(first.getDistinguishingFeatures());

                String secondText =
                        safeText(second.getDescription()) + " "
                                + safeText(second.getDistinguishingFeatures());

                return textSimilarity(firstText, secondText);
        }

        private Double compareOptionalText(
                String first,
                String second
        ) {

                if (first == null || first.isBlank()
                        || second == null || second.isBlank()) {
                return null;
                }

                return textSimilarity(first, second);
        }

        private double compareDates(LocalDate first, LocalDate second) {

                if (first == null || second == null) {
                return 0;
                }

                long difference = Math.abs(
                        ChronoUnit.DAYS.between(first, second)
                );

                if (difference >= MAX_DATE_DIFFERENCE) {
                return 0;
                }

                return 100.0 * (1.0 - (double) difference
                        / MAX_DATE_DIFFERENCE);
        }

        private double textSimilarity(String first, String second) {

                Set<String> firstWords = getWords(first);
                Set<String> secondWords = getWords(second);

                if (firstWords.isEmpty() || secondWords.isEmpty()) {
                return 0;
                }

                Set<String> intersection = new HashSet<>(firstWords);
                intersection.retainAll(secondWords);

                Set<String> union = new HashSet<>(firstWords);
                union.addAll(secondWords);

                return 100.0 * intersection.size() / union.size();
        }

        private Set<String> getWords(String text) {

                Set<String> words = new HashSet<>();

                if (text == null || text.isBlank()) {
                return words;
                }

                String[] parts = text.toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9\\s]", " ")
                        .split("\\s+");

                for (String part : parts) {

                if (!part.isBlank() && !STOP_WORDS.contains(part)) {
                        words.add(part);
                }
                }

                return words;
        }

        private String buildExplanation(
                Map<String, Double> rawScores,
                Map<String, Double> breakdown,
                double totalScore
        ) {

                StringBuilder explanation = new StringBuilder();

                explanation.append("Overall similarity: ")
                        .append(totalScore)
                        .append("/100. Breakdown: ");

                for (String factor : rawScores.keySet()) {

                explanation.append(factor)
                        .append(" similarity ")
                        .append(round(rawScores.get(factor)))
                        .append("% (contributes ")
                        .append(breakdown.get(factor))
                        .append(" points); ");
                }

                if (!rawScores.containsKey("Color and Brand")) {
                explanation.append(
                        "Color and brand could not be compared because "
                                + "one or both reports lack those details. "
                );
                }

                if (!rawScores.containsKey("Image")) {
                explanation.append(
                        "Image similarity could not be calculated because "
                                + "one or both reports lack usable photos. "
                );
                }

                return explanation.toString();
        }

                private void validateUser(User user) throws SQLException {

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
                }

        private void validateReportAccess(
                ItemReport report,
                User currentUser
        ) {

                boolean isAdmin =
                        currentUser.getRole() == UserRole.ADMIN;

                boolean isOwner =
                        report.getReporter() != null
                                && report.getReporter().getId()
                                == currentUser.getId();

                if (!isAdmin && !isOwner) {
                throw new SecurityException(
                        "You are not allowed to view matches for this report."
                );
                }
        }

        private String safeText(String text) {
                return text == null ? "" : text;
        }

        private double round(double value) {
                return Math.round(value * 100.0) / 100.0;
        }
}
