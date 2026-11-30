package com.smartlostfound.model;

import java.time.LocalDateTime;

import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;

public class SavedSearch {

    private int id;
    private int userId;
    private String name;
    private String keyword;
    private ReportType reportType;
    private Integer categoryId;
    private ItemStatus status;
    private LocalDateTime createdAt;

    public SavedSearch() {
    }

    public SavedSearch(
            int userId,
            String name,
            String keyword,
            ReportType reportType,
            Integer categoryId,
            ItemStatus status) {

        this.userId = userId;
        this.name = name;
        this.keyword = keyword;
        this.reportType = reportType;
        this.categoryId = categoryId;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}