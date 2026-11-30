
package com.smartlostfound.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.smartlostfound.model.Category;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JsonManager {

    private static final int CURRENT_VERSION =
        JsonVersion.CURRENT_VERSION;

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    // =========================================
    // EXPORT REPORTS
    // =========================================

    public void exportReports(
            List<ItemReport> reports,
            Path filePath
    ) throws IOException {

        if (reports == null || filePath == null) {
            throw new IllegalArgumentException(
                    "Reports and file path are required."
            );
        }

        ExportData exportData = new ExportData();

        exportData.version = CURRENT_VERSION;
        exportData.exportedAt = LocalDateTime.now().toString();
        exportData.reports = new ArrayList<>();

        for (ItemReport report : reports) {

            if (report == null) {
                continue;
            }

            exportData.reports.add(toReportData(report));
        }

        Path parent = filePath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (Writer writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8
        )) {
            GSON.toJson(exportData, writer);
        }
    }

    // =========================================
    // IMPORT REPORTS
    // =========================================

    public List<ItemReport> importReports(
            Path filePath
    ) throws IOException {

        if (filePath == null || !Files.isRegularFile(filePath)) {
            throw new IOException(
                    "JSON file does not exist."
            );
        }

        if (Files.size(filePath) > 10 * 1024 * 1024) {
            throw new IOException(
                    "JSON file exceeds the 10 MB size limit."
            );
        }

        ExportData exportData;

        try (Reader reader = Files.newBufferedReader(
                filePath,
                StandardCharsets.UTF_8
        )) {
            exportData = GSON.fromJson(reader, ExportData.class);
        } catch (Exception e) {
            throw new IOException(
                    "Could not read the JSON file.", e
            );
        }

        if (exportData == null) {
            throw new IOException(
                    "JSON file is empty or invalid."
            );
        }

        if (!JsonVersion.isSupported(exportData.version)) {
            throw new IOException(
                    "Unsupported JSON version: " + exportData.version
            );
        }

        if (exportData.reports == null) {
            throw new IOException(
                    "JSON file does not contain reports."
            );
        }

        List<ItemReport> importedReports = new ArrayList<>();

        for (ReportData data : exportData.reports) {

            if (data == null) {
                throw new IOException(
                        "JSON contains an empty report."
                );
            }

            importedReports.add(toItemReport(data));
        }

        return importedReports;
    }

    // =========================================
    // CONVERT MODEL TO JSON DATA
    // =========================================

    private ReportData toReportData(ItemReport report) {

        ReportData data = new ReportData();

        data.reportType = report.getReportType().name();
        data.title = report.getTitle();
        data.description = report.getDescription();

        if (report.getCategory() != null) {

            data.categoryId = report.getCategory().getId();
            data.categoryName = report.getCategory().getName();
            data.categoryDescription =
                    report.getCategory().getDescription();
        }

        data.color = report.getColor();
        data.brand = report.getBrand();

        data.itemDate = report.getItemDate() == null
                ? null
                : report.getItemDate().toString();

        data.location = report.getLocation();
        data.distinguishingFeatures =
                report.getDistinguishingFeatures();

        data.status = report.getStatus() == null
                ? null
                : report.getStatus().name();

        data.createdAt = report.getCreatedAt() == null
                ? null
                : report.getCreatedAt().toString();

        return data;
    }

    // =========================================
    // CONVERT JSON DATA TO MODEL
    // =========================================

    private ItemReport toItemReport(ReportData data)
            throws IOException {

        if (data.reportType == null ||
                data.reportType.isBlank()) {

            throw new IOException(
                    "Report type is missing."
            );
        }

        if (data.title == null ||
                data.title.isBlank()) {

            throw new IOException(
                    "A report title is missing."
            );
        }

        if (data.description == null ||
                data.description.isBlank()) {

            throw new IOException(
                    "A report description is missing."
            );
        }

        ReportType reportType;

        try {
            reportType = ReportType.valueOf(
                    data.reportType.toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new IOException(
                    "Invalid report type: " + data.reportType
            );
        }

        Category category = null;

        if (data.categoryId > 0 ||
                data.categoryName != null) {

            category = new Category(
                    data.categoryId,
                    data.categoryName,
                    data.categoryDescription
            );
        }

        ItemStatus status = null;

        if (data.status != null && !data.status.isBlank()) {

            try {
                status = ItemStatus.valueOf(
                        data.status.toUpperCase()
                );
            } catch (IllegalArgumentException e) {
                throw new IOException(
                        "Invalid item status: " + data.status
                );
            }
        }

        LocalDate itemDate = null;
        LocalDateTime createdAt = null;

        try {

            if (data.itemDate != null) {
                itemDate = LocalDate.parse(data.itemDate);
            }

            if (data.createdAt != null) {
                createdAt = LocalDateTime.parse(data.createdAt);
            }

        } catch (Exception e) {
            throw new IOException(
                    "Invalid report date information."
            );
        }

        if (reportType == ReportType.LOST) {

            return new LostReport(
                    0,
                    null,
                    data.title.trim(),
                    data.description.trim(),
                    category,
                    data.color,
                    data.brand,
                    itemDate,
                    data.location,
                    data.distinguishingFeatures,
                    null,
                    status,
                    createdAt
            );
        }

        return new FoundReport(
                0,
                null,
                data.title.trim(),
                data.description.trim(),
                category,
                data.color,
                data.brand,
                itemDate,
                data.location,
                data.distinguishingFeatures,
                null,
                status,
                createdAt
        );
    }

    // =========================================
    // JSON DATA STRUCTURES
    // =========================================

    private static class ExportData {

        int version;
        String exportedAt;
        List<ReportData> reports;
    }

    private static class ReportData {

        String reportType;

        String title;
        String description;

        int categoryId;
        String categoryName;
        String categoryDescription;

        String color;
        String brand;

        String itemDate;
        String location;
        String distinguishingFeatures;

        String status;
        String createdAt;
    }
}
