
package com.smartlostfound.dao;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.smartlostfound.database.DatabaseConnection;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.MatchResult;

import java.lang.reflect.Type;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MatchResultDAO {

    private final Gson gson = new Gson();

    private static final Type SCORE_MAP_TYPE =
            new TypeToken<Map<String, Double>>() {}.getType();

    // Save a new match or update an existing match.
    public void saveOrUpdate(MatchResult match) throws SQLException {

        String sql = """
                INSERT INTO match_results (
                    lost_report_id,
                    found_report_id,
                    total_score,
                    score_breakdown,
                    explanation,
                    created_at
                )
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    id = LAST_INSERT_ID(id),
                    total_score = VALUES(total_score),
                    score_breakdown = VALUES(score_breakdown),
                    explanation = VALUES(explanation),
                    created_at = CURRENT_TIMESTAMP
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             PreparedStatement.RETURN_GENERATED_KEYS
                     )) {

            statement.setInt(1, match.getLostReport().getId());
            statement.setInt(2, match.getFoundReport().getId());
            statement.setDouble(3, match.getTotalScore());

            statement.setString(
                    4,
                    gson.toJson(match.getScoreBreakdown())
            );

            statement.setString(5, match.getExplanation());

            statement.setTimestamp(
                    6,
                    Timestamp.valueOf(match.getCreatedAt())
            );

            statement.executeUpdate();

            try (ResultSet generatedKeys =
                         statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {
                    match.setId(generatedKeys.getInt(1));
                }
            }
        }
    }

    // Find a match using both report IDs.
    public Optional<MatchResult> findByPair(
            int lostReportId,
            int foundReportId
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM match_results
                WHERE lost_report_id = ?
                  AND found_report_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, lostReportId);
            statement.setInt(2, foundReportId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return Optional.of(mapMatchResult(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    // Find all matches associated with a lost report.
    public List<MatchResult> findByLostReportId(
            int lostReportId
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM match_results
                WHERE lost_report_id = ?
                ORDER BY total_score DESC
                """;

        return findMatches(sql, lostReportId);
    }

    // Find all matches associated with a found report.
    public List<MatchResult> findByFoundReportId(
            int foundReportId
    ) throws SQLException {

        String sql = """
                SELECT *
                FROM match_results
                WHERE found_report_id = ?
                ORDER BY total_score DESC
                """;

        return findMatches(sql, foundReportId);
    }

    private List<MatchResult> findMatches(
            String sql,
            int reportId
    ) throws SQLException {

        List<MatchResult> matches = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, reportId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    matches.add(mapMatchResult(resultSet));
                }
            }
        }

        return matches;
    }

    // Convert a database row into a MatchResult object.
    private MatchResult mapMatchResult(
            ResultSet resultSet
    ) throws SQLException {

        MatchResult match = new MatchResult();

        LostReport lostReport = new LostReport();
        lostReport.setId(resultSet.getInt("lost_report_id"));

        FoundReport foundReport = new FoundReport();
        foundReport.setId(resultSet.getInt("found_report_id"));

        match.setId(resultSet.getInt("id"));
        match.setLostReport(lostReport);
        match.setFoundReport(foundReport);

        match.setTotalScore(resultSet.getDouble("total_score"));

        String breakdownJson =
                resultSet.getString("score_breakdown");

        Map<String, Double> breakdown =
                gson.fromJson(breakdownJson, SCORE_MAP_TYPE);

        match.setScoreBreakdown(breakdown);

        match.setExplanation(resultSet.getString("explanation"));

        Timestamp timestamp = resultSet.getTimestamp("created_at");

        if (timestamp != null) {
            match.setCreatedAt(timestamp.toLocalDateTime());
        }

        return match;
    }
}
