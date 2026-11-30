
package com.smartlostfound.model;

import java.time.LocalDateTime;

import com.smartlostfound.model.enums.ClaimStatus;

public class Claim {

    private int id;
    private FoundReport foundReport;
    private User claimant;

    private String evidenceDescription;
    private String evidenceFilePath;

    private ClaimStatus status;
    private User reviewer;
    private String reviewReason;

    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private LocalDateTime returnedAt;

    // Empty constructor
    public Claim() {
    }

    // Constructor
    public Claim(
            int id,
            FoundReport foundReport,
            User claimant,
            String evidenceDescription,
            String evidenceFilePath,
            ClaimStatus status,
            User reviewer,
            String reviewReason,
            LocalDateTime submittedAt,
            LocalDateTime reviewedAt,
            LocalDateTime returnedAt) {

        this.id = id;
        this.foundReport = foundReport;
        this.claimant = claimant;
        this.evidenceDescription = evidenceDescription;
        this.evidenceFilePath = evidenceFilePath;
        this.status = status;
        this.reviewer = reviewer;
        this.reviewReason = reviewReason;
        this.submittedAt = submittedAt;
        this.reviewedAt = reviewedAt;
        this.returnedAt = returnedAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public FoundReport getFoundReport() {
        return foundReport;
    }

    public void setFoundReport(FoundReport foundReport) {
        this.foundReport = foundReport;
    }

    public User getClaimant() {
        return claimant;
    }

    public void setClaimant(User claimant) {
        this.claimant = claimant;
    }

    public String getEvidenceDescription() {
        return evidenceDescription;
    }

    public void setEvidenceDescription(String evidenceDescription) {
        this.evidenceDescription = evidenceDescription;
    }

    public String getEvidenceFilePath() {
        return evidenceFilePath;
    }

    public void setEvidenceFilePath(String evidenceFilePath) {
        this.evidenceFilePath = evidenceFilePath;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public User getReviewer() {
        return reviewer;
    }

    public void setReviewer(User reviewer) {
        this.reviewer = reviewer;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public void setReviewReason(String reviewReason) {
        this.reviewReason = reviewReason;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }
}
