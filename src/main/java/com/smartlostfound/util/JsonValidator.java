
package com.smartlostfound.util;

import com.smartlostfound.model.Category;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.enums.ReportType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class JsonValidator {

    public List<String> validateReports(
            List<ItemReport> importedReports,
            List<ItemReport> existingReports) {

        List<String> errors = new ArrayList<>();

        if (importedReports == null || importedReports.isEmpty()) {
            errors.add("The JSON file contains no reports.");
            return errors;
        }

        Set<String> existingKeys = new HashSet<>();
        Set<String> importedKeys = new HashSet<>();

        if (existingReports != null) {
            for (ItemReport report : existingReports) {
                if (report != null) {
                    existingKeys.add(createReportKey(report));
                }
            }
        }

        for (int i = 0; i < importedReports.size(); i++) {

            ItemReport report = importedReports.get(i);
            int number = i + 1;

            if (report == null) {
                errors.add("Report " + number + " is empty.");
                continue;
            }

            boolean invalid = false;

            if (isEmpty(report.getTitle())) {
                errors.add("Report " + number + ": title is missing.");
                invalid = true;
            }

            if (isEmpty(report.getDescription())) {
                errors.add("Report " + number + ": description is missing.");
                invalid = true;
            }

            if (report.getReportType() == null) {
                errors.add("Report " + number + ": invalid report type.");
                invalid = true;
            }

            Category category = report.getCategory();

            if (category == null) {
                errors.add("Report " + number + ": category is missing.");
                invalid = true;
            } else if (category.getId() <= 0) {
                errors.add("Report " + number + ": invalid category ID.");
                invalid = true;
            }

            if (report.getItemDate() == null) {
                errors.add("Report " + number + ": item date is missing.");
                invalid = true;
            }

            if (isEmpty(report.getLocation())) {
                errors.add("Report " + number + ": location is missing.");
                invalid = true;
            }

            if (invalid) {
                continue;
            }

            String key = createReportKey(report);

            if (existingKeys.contains(key)) {
                errors.add(
                        "Report " + number +
                        " already exists in the database."
                );
            } else if (!importedKeys.add(key)) {
                errors.add(
                        "Report " + number +
                        " is duplicated inside the JSON file."
                );
            }
        }

        return errors;
    }

    private String createReportKey(ItemReport report) {

        Category category = report.getCategory();

        String categoryName = category == null
                ? ""
                : category.getName();

        return String.join("|",
                normalize(report.getReportType() == null
                        ? null : report.getReportType().name()),
                normalize(report.getTitle()),
                normalize(report.getDescription()),
                normalize(categoryName),
                normalize(report.getColor()),
                normalize(report.getBrand()),
                normalize(report.getItemDate() == null
                        ? null : report.getItemDate().toString()),
                normalize(report.getLocation()),
                normalize(report.getDistinguishingFeatures())
        );
    }

    private String normalize(String value) {
        return value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}
