package com.smartlostfound.model;

public class UserPreferences {

    private int userId;

    private boolean matchNotifications = true;
    private boolean claimNotifications = true;
    private boolean reportNotifications = true;
    private boolean emailNotifications = false;

    private String dateFormat = "DD/MM/YYYY";
    private String dashboardLayout = "Standard";

    private boolean publicProfile = true;
    private boolean showEmail = false;

    private String language = "en";

    public UserPreferences() {
    }

    public UserPreferences(int userId) {
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public boolean isMatchNotifications() {
        return matchNotifications;
    }

    public void setMatchNotifications(boolean matchNotifications) {
        this.matchNotifications = matchNotifications;
    }

    public boolean isClaimNotifications() {
        return claimNotifications;
    }

    public void setClaimNotifications(boolean claimNotifications) {
        this.claimNotifications = claimNotifications;
    }

    public boolean isReportNotifications() {
        return reportNotifications;
    }

    public void setReportNotifications(boolean reportNotifications) {
        this.reportNotifications = reportNotifications;
    }

    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public String getDashboardLayout() {
        return dashboardLayout;
    }

    public void setDashboardLayout(String dashboardLayout) {
        this.dashboardLayout = dashboardLayout;
    }

    public boolean isPublicProfile() {
        return publicProfile;
    }

    public void setPublicProfile(boolean publicProfile) {
        this.publicProfile = publicProfile;
    }

    public boolean isShowEmail() {
        return showEmail;
    }

    public void setShowEmail(boolean showEmail) {
        this.showEmail = showEmail;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}