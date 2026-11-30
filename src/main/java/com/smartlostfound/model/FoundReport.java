package com.smartlostfound.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;

public class FoundReport extends ItemReport {

    public FoundReport() {
    }

    public FoundReport(
            int id,
            User reporter,
            String title,
            String description,
            Category category,
            String color,
            String brand,
            LocalDate itemDate,
            String location,
            String distinguishingFeatures,
            String imagePath,
            ItemStatus status,
            LocalDateTime createdAt) {

        super(
            id, reporter, title, description, category,
            color, brand, itemDate, location,
            distinguishingFeatures, imagePath, status, createdAt
        );
    }

    @Override
    public ReportType getReportType() {
        return ReportType.FOUND;
    }
}