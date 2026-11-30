
package com.smartlostfound.task;

import com.smartlostfound.model.ItemReport;
import com.smartlostfound.util.JsonManager;

import javafx.concurrent.Task;

import java.nio.file.Path;
import java.util.List;

public class JsonImportTask extends Task<List<ItemReport>> {

    private final JsonManager jsonManager;
    private final Path filePath;

    public JsonImportTask(JsonManager jsonManager, Path filePath) {
        this.jsonManager = jsonManager;
        this.filePath = filePath;
    }

    @Override
    protected List<ItemReport> call() throws Exception {

        updateMessage("Reading JSON file...");

        if (isCancelled()) {
            return List.of();
        }

        List<ItemReport> reports =
                jsonManager.importReports(filePath);

        updateMessage(
                "Successfully read " + reports.size() + " reports."
        );

        return reports;
    }
}
