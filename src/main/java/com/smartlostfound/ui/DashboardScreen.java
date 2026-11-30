
package com.smartlostfound.ui;

import java.util.List;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.User;
import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.scene.Parent;


import com.smartlostfound.ui.components.DashboardChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.smartlostfound.model.DashboardStats;
import com.smartlostfound.service.DashboardService;

import javafx.concurrent.Task;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import com.smartlostfound.model.DashboardActivity;
import java.time.LocalDateTime;


import java.time.Duration;

import com.smartlostfound.model.UserPreferences;
import com.smartlostfound.service.UserPreferencesService;
import com.smartlostfound.task.StatisticsTask;

public class DashboardScreen {

    private Stage stage;
    private BorderPane root;

    private final DashboardService dashboardService =
            new DashboardService();

    private DashboardChart monthlyChart;

    private Label lostValueLabel;
    private Label foundValueLabel;
    private Label returnedValueLabel;
    private Label claimsValueLabel;

    private final UserPreferencesService preferencesService =
            new UserPreferencesService();

    private VBox dashboardContent;
    private HBox statistics;
    private HBox lowerSection;

    private VBox chartCard;
    private VBox activityCard;
    private VBox activityEntries;


    private String dateFormatPattern = "dd/MM/yyyy";
    private boolean compactLayout = false;


    public DashboardScreen(Stage stage) {

        this.stage = stage;

        createUI();
    }

    private void createUI() {

        // Main layout
        root = new BorderPane();

        root.setStyle(
            "-fx-background-color: #F5F3EC;"
        );

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Dashboard",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        dashboardContent = new VBox(25);

        dashboardContent.setPadding(
                new Insets(35, 40, 35, 40)
        );

        // Header
        VBox header = new VBox(7);

        Label title = new Label("Dashboard");

        title.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;"
        );

        User currentUser = AppSession.getCurrentUser();

        String firstName = currentUser.getFullName()
                .split("\\s+")[0];

        Label subtitle = new Label(
                "Welcome back, " + firstName + "!"
        );

        subtitle.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;"
        );

        header.getChildren().addAll(title, subtitle);

        // Statistics section
        statistics = new HBox(18);

        VBox lostCard = createStatCard(
                "Lost Items",
                "...",
                "Items reported lost",
                "#D6AA57"
        );
        lostValueLabel = getStatValueLabel(lostCard);

        VBox foundCard = createStatCard(
                "Found Items",
                "...",
                "Items reported found",
                "#245747"
        );
        foundValueLabel = getStatValueLabel(foundCard);

        VBox returnedCard = createStatCard(
                "Successful Returns",
                "...",
                "Items reunited",
                "#438B70"
        );
        returnedValueLabel = getStatValueLabel(returnedCard);

        VBox claimsCard = createStatCard(
                "Pending Claims",
                "...",
                "Awaiting review",
                "#C58C43"
        );
        claimsValueLabel = getStatValueLabel(claimsCard);

        statistics.getChildren().addAll(
            lostCard,
            foundCard,
            returnedCard,
            claimsCard
        );

        // Allow cards to share available width
        HBox.setHgrow(lostCard, Priority.ALWAYS);
        HBox.setHgrow(foundCard, Priority.ALWAYS);
        HBox.setHgrow(returnedCard, Priority.ALWAYS);
        HBox.setHgrow(claimsCard, Priority.ALWAYS);

        // Lower section
        lowerSection = new HBox(20);

        // Chart
        chartCard = createChartCard();

        HBox.setHgrow(chartCard, Priority.ALWAYS);

        // Recent activity
        activityCard = createActivityCard();

        activityCard.setPrefWidth(300);
        activityCard.setMinWidth(260);

        lowerSection.getChildren().addAll(
            chartCard,
            activityCard
        );

        // Assemble content
        dashboardContent.getChildren().addAll(
            header,
            statistics,
            lowerSection
        );

        ScrollPane scrollPane = new ScrollPane(dashboardContent);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        // Keyboard navigation
        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );

        loadDashboardData();
        loadRecentActivities();
        loadDisplayPreferences();
    }

    // Create a statistics card
    private VBox createStatCard(
        String title,
        String value,
        String description,
        String accentColor
    ) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(20));

        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E8EAE3;" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1px;"
        );

        // Accent indicator
        Region indicator = new Region();

        indicator.setPrefSize(35, 4);

        indicator.setMaxSize(35, 4);

        indicator.setStyle(
            "-fx-background-color: " + accentColor + ";" +
            "-fx-background-radius: 5;"
        );

        // Title
        Label titleLabel = new Label(title);

        titleLabel.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI';"
        );

        // Value
        Label valueLabel = new Label(value);

        valueLabel.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';"
        );

        // Description
        Label descriptionLabel = new Label(description);

        descriptionLabel.setStyle(
            "-fx-text-fill: #9AA69F;" +
            "-fx-font-size: 10px;" +
            "-fx-font-family: 'Segoe UI';"
        );

        card.getChildren().addAll(
            indicator,
            titleLabel,
            valueLabel,
            descriptionLabel
        );

        return card;
    }

    // Create the chart section
    private VBox createChartCard() {

        VBox card = new VBox(18);

        card.setPadding(new Insets(22));

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E8EAE3;" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1px;"
        );

        Label title = new Label("Monthly Reports");

        title.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Lost and found reports over the last six months."
        );

        subtitle.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 11px;"
        );

        monthlyChart = new DashboardChart();

        monthlyChart.setPrefHeight(280);
        monthlyChart.setMinHeight(240);
        monthlyChart.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(
            title,
            subtitle,
            monthlyChart
        );

        VBox.setVgrow(monthlyChart, Priority.ALWAYS);

        return card;
    }

    // Create recent activity section
    private VBox createActivityCard() {

        VBox card = new VBox(18);

        card.setPadding(new Insets(22));

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E8EAE3;" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1px;"
        );

        Label title = new Label("Recent Activity");

        title.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;"
        );

        activityEntries = new VBox(17);

        Label loadingLabel = new Label("Loading recent activity...");
        loadingLabel.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 11px;"
        );

        activityEntries.getChildren().add(loadingLabel);

        card.getChildren().addAll(
            title,
            activityEntries
        );

        return card;
    }

    // Create one activity entry
    private VBox createActivity(
        String activity,
        String item,
        String time
    ) {

        VBox entry = new VBox(5);

        Label activityLabel = new Label(activity);

        activityLabel.setStyle(
            "-fx-text-fill: #29483C;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );

        Label itemLabel = new Label(item);

        itemLabel.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 11px;"
        );

        Label timeLabel = new Label(time);

        timeLabel.setStyle(
            "-fx-text-fill: #A5AEA8;" +
            "-fx-font-size: 10px;"
        );

        entry.getChildren().addAll(
            activityLabel,
            itemLabel,
            timeLabel
        );

        return entry;
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Dashboard":
                return;

            case "Lost Items":
                LostItemsScreen lostItems = new LostItemsScreen(stage);
                stage.getScene().setRoot(lostItems.getView());
                break;

            case "Found Items":
                FoundItemsScreen foundItems = new FoundItemsScreen(stage);
                stage.getScene().setRoot(foundItems.getView());
                break;

            case "Logout":
                LoginScreen loginScreen = new LoginScreen(stage);
                stage.getScene().setRoot(loginScreen.getView());
                break;
            case "Report Item":
                ReportItemScreen reportScreen = new ReportItemScreen(stage);
                stage.getScene().setRoot(reportScreen.getView());
                break;

            case "Claims":
                ClaimsScreen claimsScreen = new ClaimsScreen(stage);
                stage.getScene().setRoot(claimsScreen.getView());
                break;

            case "Notifications":
                NotificationsScreen notificationsScreen =
                    new NotificationsScreen(stage);

                stage.getScene().setRoot(notificationsScreen.getView());
                break;

            case "Profile":
                ProfileScreen profileScreen = new ProfileScreen(stage);
                stage.getScene().setRoot(profileScreen.getView());
                break;

            case "Settings":
                SettingsScreen settingsScreen = new SettingsScreen(stage);
                stage.getScene().setRoot(settingsScreen.getView());
                break;

            case "Claims Review":
                AdminClaimsScreen adminClaims = new AdminClaimsScreen(stage);
                stage.getScene().setRoot(adminClaims.getView());
                break;

            case "Potential Matches":
                PotentialMatchesScreen matchesScreen =
                        new PotentialMatchesScreen(stage);

                stage.getScene().setRoot(matchesScreen.getView());
                break;

            case "Favorites":
                FavoritesScreen favorites = new FavoritesScreen(stage);
                stage.getScene().setRoot(favorites.getView());
                break;
            
            case "Saved Searches":
                SavedSearchesScreen savedSearches =
                        new SavedSearchesScreen(stage);

                stage.getScene().setRoot(savedSearches.getView());
                break;

            default:
                showMessage(
                    "Navigation",
                    page + " screen will be implemented soon."
                );
        }
    }

    private void loadDashboardData() {

        StatisticsTask task = new StatisticsTask(dashboardService);

        task.setOnSucceeded(event -> {

            DashboardStats stats = task.getValue();

            // Update statistic cards.
            updateStatCard(
                    "Lost Items",
                    stats.getTotalLostReports()
            );

            updateStatCard(
                    "Found Items",
                    stats.getTotalFoundReports()
            );

            updateStatCard(
                    "Successful Returns",
                    stats.getSuccessfulReturns()
            );

            updateStatCard(
                    "Pending Claims",
                    stats.getPendingClaims()
            );

            // Update monthly chart.
            updateMonthlyChart(stats.getMonthlyReportCounts());
        });

        task.setOnFailed(event -> {

            Throwable error = task.getException();

            showMessage(
                    "Dashboard Error",
                    "Could not load dashboard statistics from the database."
            );

            if (error != null) {
                error.printStackTrace();
            }
        });

        Thread thread = new Thread(task, "dashboard-data-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private void updateStatCard(String title, int value) {

        switch (title) {

            case "Lost Items" ->
                    lostValueLabel.setText(String.valueOf(value));

            case "Found Items" ->
                    foundValueLabel.setText(String.valueOf(value));

            case "Successful Returns" ->
                    returnedValueLabel.setText(String.valueOf(value));

            case "Pending Claims" ->
                    claimsValueLabel.setText(String.valueOf(value));
        }
    }

    private void updateMonthlyChart(
            Map<YearMonth, int[]> monthlyCounts) {

        monthlyChart.setMonthlyReportCounts(monthlyCounts);
    }

    private Label getStatValueLabel(VBox card) {

        return (Label) card.getChildren().get(2);
    }

    private void loadRecentActivities() {

        Task<List<DashboardActivity>> task = new Task<>() {

            @Override
            protected List<DashboardActivity> call() throws Exception {

                return dashboardService.getRecentActivities(8);
            }
        };

        task.setOnSucceeded(event -> {

            List<DashboardActivity> activities = task.getValue();

            activityEntries.getChildren().clear();

            if (activities.isEmpty()) {

                Label emptyLabel = new Label(
                        "No recent activity yet."
                );

                emptyLabel.setStyle(
                        "-fx-text-fill: #78877F;" +
                        "-fx-font-size: 11px;"
                );

                activityEntries.getChildren().add(emptyLabel);
                return;
            }

            for (DashboardActivity activity : activities) {

                activityEntries.getChildren().add(
                        createActivity(
                                activity.getActivity(),
                                activity.getItem(),
                                formatRelativeTime(activity.getTime())
                        )
                );
            }
        });

        task.setOnFailed(event -> {

            activityEntries.getChildren().clear();

            Label errorLabel = new Label(
                    "Could not load recent activity."
            );

            errorLabel.setStyle(
                    "-fx-text-fill: #B45B50;" +
                    "-fx-font-size: 11px;"
            );

            activityEntries.getChildren().add(errorLabel);

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task, "recent-activity-loader");
        thread.setDaemon(true);
        thread.start();
    }

    
    private String formatRelativeTime(LocalDateTime time) {

        if (time == null) {
            return "Unknown time";
        }

        Duration duration = Duration.between(
                time,
                LocalDateTime.now()
        );

        long minutes = duration.toMinutes();

        if (minutes < 1) {
            return "Just now";
        }

        if (minutes < 60) {
            return minutes + (minutes == 1
                    ? " minute ago"
                    : " minutes ago");
        }

        long hours = duration.toHours();

        if (hours < 24) {
            return hours + (hours == 1
                    ? " hour ago"
                    : " hours ago");
        }

        // Use the selected date format after 24 hours.
        return time.format(
                DateTimeFormatter.ofPattern(dateFormatPattern)
        );
    }


    private void loadDisplayPreferences() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            return;
        }

        Task<UserPreferences> task = new Task<>() {

            @Override
            protected UserPreferences call() throws Exception {

                return preferencesService.getPreferences(
                        currentUser.getId()
                );
            }
        };

        task.setOnSucceeded(event -> {

            UserPreferences preferences = task.getValue();

            // Convert the selected date format
            switch (preferences.getDateFormat()) {

                case "DD/MM/YYYY" ->
                        dateFormatPattern = "dd/MM/yyyy";

                case "MM/DD/YYYY" ->
                        dateFormatPattern = "MM/dd/yyyy";

                case "YYYY-MM-DD" ->
                        dateFormatPattern = "yyyy-MM-dd";

                default ->
                        dateFormatPattern = "dd/MM/yyyy";
            }

            // Determine dashboard layout
            compactLayout = preferences.getDashboardLayout()
                    .equals("Compact");

            applyDashboardLayout();

            // Refresh activities using the selected date format
            loadRecentActivities();
        });

        task.setOnFailed(event -> {

            System.err.println(
                    "Could not load dashboard preferences:"
            );

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task, "dashboard-preferences-loader");
        thread.setDaemon(true);
        thread.start();
    }

    
    private void applyDashboardLayout() {

        if (compactLayout) {

            // Main dashboard
            dashboardContent.setSpacing(13);
            dashboardContent.setPadding(
                    new Insets(18, 22, 18, 22)
            );

            // Statistics cards
            statistics.setSpacing(10);

            for (var node : statistics.getChildren()) {

                if (node instanceof VBox card) {

                    card.setSpacing(6);
                    card.setPadding(new Insets(12));

                    // Smaller statistic values
                    Label value = (Label) card.getChildren().get(2);

                    value.setStyle(
                            "-fx-text-fill: #183D32;" +
                            "-fx-font-size: 22px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Segoe UI';"
                    );
                }
            }

            // Lower section
            lowerSection.setSpacing(12);

            // Chart
            chartCard.setSpacing(10);
            chartCard.setPadding(new Insets(14));

            monthlyChart.setPrefHeight(190);
            monthlyChart.setMinHeight(170);

            // Recent activity
            activityCard.setSpacing(12);
            activityCard.setPadding(new Insets(14));

            activityCard.setPrefWidth(240);
            activityCard.setMinWidth(210);

            activityEntries.setSpacing(9);

        } else {

            // Restore standard dashboard
            dashboardContent.setSpacing(25);
            dashboardContent.setPadding(
                    new Insets(35, 40, 35, 40)
            );

            // Statistics cards
            statistics.setSpacing(18);

            for (var node : statistics.getChildren()) {

                if (node instanceof VBox card) {

                    card.setSpacing(12);
                    card.setPadding(new Insets(20));

                    Label value = (Label) card.getChildren().get(2);

                    value.setStyle(
                            "-fx-text-fill: #183D32;" +
                            "-fx-font-size: 27px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Segoe UI';"
                    );
                }
            }

            // Lower section
            lowerSection.setSpacing(20);

            // Chart
            chartCard.setSpacing(18);
            chartCard.setPadding(new Insets(22));

            monthlyChart.setPrefHeight(280);
            monthlyChart.setMinHeight(240);

            // Recent activity
            activityCard.setSpacing(18);
            activityCard.setPadding(new Insets(22));

            activityCard.setPrefWidth(300);
            activityCard.setMinWidth(260);

            activityEntries.setSpacing(17);
        }
    }


    public Parent getView() {
        return root;
    }
}
