
package com.smartlostfound.model;

import java.time.YearMonth;
import java.util.Map;

public class DashboardStats {

    private int totalLostReports;
    private int totalFoundReports;
    private int successfulReturns;
    private int pendingClaims;

    // Each array contains: [lost reports, found reports].
    private Map<YearMonth, int[]> monthlyReportCounts;

    public DashboardStats() {
    }

    public DashboardStats(
            int totalLostReports,
            int totalFoundReports,
            int successfulReturns,
            int pendingClaims,
            Map<YearMonth, int[]> monthlyReportCounts
    ) {
        this.totalLostReports = totalLostReports;
        this.totalFoundReports = totalFoundReports;
        this.successfulReturns = successfulReturns;
        this.pendingClaims = pendingClaims;
        this.monthlyReportCounts = monthlyReportCounts;
    }

    public int getTotalLostReports() {
        return totalLostReports;
    }

    public void setTotalLostReports(int totalLostReports) {
        this.totalLostReports = totalLostReports;
    }

    public int getTotalFoundReports() {
        return totalFoundReports;
    }

    public void setTotalFoundReports(int totalFoundReports) {
        this.totalFoundReports = totalFoundReports;
    }

    public int getSuccessfulReturns() {
        return successfulReturns;
    }

    public void setSuccessfulReturns(int successfulReturns) {
        this.successfulReturns = successfulReturns;
    }

    public int getPendingClaims() {
        return pendingClaims;
    }

    public void setPendingClaims(int pendingClaims) {
        this.pendingClaims = pendingClaims;
    }

    public Map<YearMonth, int[]> getMonthlyReportCounts() {
        return monthlyReportCounts;
    }

    public void setMonthlyReportCounts(
            Map<YearMonth, int[]> monthlyReportCounts
    ) {
        this.monthlyReportCounts = monthlyReportCounts;
    }
}
