
package com.smartlostfound.task;

import com.smartlostfound.model.ItemReport;
import com.smartlostfound.util.JsonManager;

import javafx.concurrent.Task;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonExportTask extends Task<Path> {

    private final JsonManager jsonManager;
    private final List<ItemReport> reports;
    private final Path filePath;

    public JsonExportTask(
            JsonManager jsonManager,
            List<ItemReport> reports,
            Path filePath) {

        this.jsonManager = jsonManager;
        this.reports = new ArrayList<>(reports);
        this.filePath = filePath;
    }

    @Override
    protected Path call() throws Exception {

        updateMessage("Preparing reports for export...");

        if (isCancelled()) {
            return null;
        }

        updateMessage("Exporting reports...");

        jsonManager.exportReports(reports, filePath);

        updateMessage("Export completed successfully.");

        return filePath;
    }
}
