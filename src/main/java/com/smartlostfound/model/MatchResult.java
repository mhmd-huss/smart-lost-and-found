
package com.smartlostfound.model;

import java.time.LocalDateTime;
import java.util.Map;

public class MatchResult {

    private int id;
    private LostReport lostReport;
    private FoundReport foundReport;

    private double totalScore;

    // Stores each matching factor and its score
    private Map<String, Double> scoreBreakdown;

    private String explanation;
    private LocalDateTime createdAt;

    // Empty constructor
    public MatchResult() {
    }

    // Constructor
    public MatchResult(
            int id,
            LostReport lostReport,
            FoundReport foundReport,
            double totalScore,
            Map<String, Double> scoreBreakdown,
            String explanation,
            LocalDateTime createdAt) {

        this.id = id;
        this.lostReport = lostReport;
        this.foundReport = foundReport;
        this.totalScore = totalScore;
        this.scoreBreakdown = scoreBreakdown;
        this.explanation = explanation;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LostReport getLostReport() {
        return lostReport;
    }

    public void setLostReport(LostReport lostReport) {
        this.lostReport = lostReport;
    }

    public FoundReport getFoundReport() {
        return foundReport;
    }

    public void setFoundReport(FoundReport foundReport) {
        this.foundReport = foundReport;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(double totalScore) {
        this.totalScore = totalScore;
    }

    public Map<String, Double> getScoreBreakdown() {
        return scoreBreakdown;
    }

    public void setScoreBreakdown(Map<String, Double> scoreBreakdown) {
        this.scoreBreakdown = scoreBreakdown;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
