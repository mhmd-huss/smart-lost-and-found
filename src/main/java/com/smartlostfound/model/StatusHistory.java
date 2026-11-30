
package com.smartlostfound.model;

import java.time.LocalDateTime;

public class StatusHistory {

    private int id;

    // "ITEM_REPORT" or "CLAIM"
    private String recordType;

    private int recordId;

    private String oldStatus;
    private String newStatus;

    private User changedBy;
    private String reason;

    private LocalDateTime changedAt;

    public StatusHistory() {
    }

    public StatusHistory(
            int id,
            String recordType,
            int recordId,
            String oldStatus,
            String newStatus,
            User changedBy,
            String reason,
            LocalDateTime changedAt) {

        this.id = id;
        this.recordType = recordType;
        this.recordId = recordId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.reason = reason;
        this.changedAt = changedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRecordType() {
        return recordType;
    }

    public void setRecordType(String recordType) {
        this.recordType = recordType;
    }

    public int getRecordId() {
        return recordId;
    }

    public void setRecordId(int recordId) {
        this.recordId = recordId;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
