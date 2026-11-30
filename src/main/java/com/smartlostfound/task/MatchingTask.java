
package com.smartlostfound.task;

import com.smartlostfound.model.MatchResult;
import com.smartlostfound.model.User;
import com.smartlostfound.service.MatchingService;

import javafx.concurrent.Task;

import java.util.List;

public class MatchingTask extends Task<List<MatchResult>> {

    private final MatchingService matchingService;
    private final int reportId;
    private final User currentUser;
    private final boolean lostReport;

    public MatchingTask(
            MatchingService matchingService,
            int reportId,
            User currentUser,
            boolean lostReport) {

        this.matchingService = matchingService;
        this.reportId = reportId;
        this.currentUser = currentUser;
        this.lostReport = lostReport;
    }

    @Override
    protected List<MatchResult> call() throws Exception {

        updateMessage("Finding potential matches...");

        if (isCancelled()) {
            return List.of();
        }

        List<MatchResult> matches;

        if (lostReport) {
            matches = matchingService.findMatchesForLostReport(
                    reportId,
                    currentUser
            );
        } else {
            matches = matchingService.findMatchesForFoundReport(
                    reportId,
                    currentUser
            );
        }

        if (isCancelled()) {
            return List.of();
        }

        updateMessage("Matching completed.");

        return matches;
    }
}
