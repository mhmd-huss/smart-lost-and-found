
package com.smartlostfound.task;

import com.smartlostfound.model.DashboardStats;
import com.smartlostfound.service.DashboardService;

import javafx.concurrent.Task;

public class StatisticsTask extends Task<DashboardStats> {

    private final DashboardService dashboardService;

    public StatisticsTask(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Override
    protected DashboardStats call() throws Exception {

        updateMessage("Loading dashboard statistics...");

        if (isCancelled()) {
            return null;
        }

        DashboardStats stats =
                dashboardService.getDashboardStats();

        if (isCancelled()) {
            return null;
        }

        updateMessage("Statistics loaded.");

        return stats;
    }
}
