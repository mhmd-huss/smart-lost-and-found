
package com.smartlostfound.ui;

import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.UserPreferences;
import com.smartlostfound.service.UserPreferencesService;

import javafx.concurrent.Task;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Objects;

import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.User;
import com.smartlostfound.service.ItemReportService;
import com.smartlostfound.util.JsonManager;
import com.smartlostfound.task.JsonImportTask;
import com.smartlostfound.task.JsonExportTask;

import javafx.scene.control.ProgressIndicator;
import javafx.stage.FileChooser;
import com.smartlostfound.util.JsonValidator;

public class SettingsScreen {

    private Stage stage;
    private BorderPane root;

    private CheckBox matchNotifications;
    private CheckBox claimNotifications;
    private CheckBox reportNotifications;
    private CheckBox emailNotifications;

    private ComboBox<String> dateFormatBox;
    private ComboBox<String> dashboardLayoutBox;

    private CheckBox publicProfile;
    private CheckBox showEmail;

    private final UserPreferencesService preferencesService =
            new UserPreferencesService();

    private final JsonManager jsonManager = new JsonManager();

    private final ItemReportService itemReportService =
            new ItemReportService();

    private Button exportDataButton;
    private Button importDataButton;

    private ProgressIndicator dataProgress;
    private Label dataStatus;

    private final JsonValidator jsonValidator = new JsonValidator();

    public SettingsScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Settings",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label("Settings");
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Customize your application preferences and privacy."
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Notification settings
        VBox notificationCard = createSettingsCard(
            "Notification Preferences",
            "Choose which notifications you want to receive."
        );

        matchNotifications = createCheckBox(
            "Possible item matches",
            true
        );

        claimNotifications = createCheckBox(
            "Claim status updates",
            true
        );

        reportNotifications = createCheckBox(
            "Report status updates",
            true
        );

        emailNotifications = createCheckBox(
            "Receive notifications by email",
            false
        );

        notificationCard.getChildren().addAll(
            matchNotifications,
            claimNotifications,
            reportNotifications,
            emailNotifications
        );

        // Display settings
        VBox displayCard = createSettingsCard(
            "Display Preferences",
            "Adjust how information is presented."
        );

        dateFormatBox = new ComboBox<>();
        dateFormatBox.getItems().addAll(
            "DD/MM/YYYY",
            "MM/DD/YYYY",
            "YYYY-MM-DD"
        );

        dateFormatBox.setValue("DD/MM/YYYY");
        dateFormatBox.setPrefWidth(200);
        dateFormatBox.setPrefHeight(40);

        dashboardLayoutBox = new ComboBox<>();
        dashboardLayoutBox.getItems().addAll(
            "Standard",
            "Compact"
        );

        dashboardLayoutBox.setValue("Standard");
        dashboardLayoutBox.setPrefWidth(200);
        dashboardLayoutBox.setPrefHeight(40);

        displayCard.getChildren().addAll(
            createPreferenceRow(
                "Date Format",
                "Choose how dates are displayed.",
                dateFormatBox
            ),
            createPreferenceRow(
                "Dashboard Layout",
                "Choose your preferred dashboard layout.",
                dashboardLayoutBox
            )
        );

        // Privacy settings
        VBox privacyCard = createSettingsCard(
            "Privacy",
            "Manage what other users can see about your account."
        );

        publicProfile = createCheckBox(
            "Allow other users to view my profile",
            true
        );

        showEmail = createCheckBox(
            "Show my email address on my profile",
            false
        );

        privacyCard.getChildren().addAll(
            publicProfile,
            showEmail
        );

        // Data Management
        VBox dataCard = createSettingsCard(
            "Data Management",
            "Import and export your lost and found reports."
        );

        // Export button
        exportDataButton = new Button("Export Reports");

        exportDataButton.setPrefHeight(40);
        exportDataButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 0 18px;" +
            "-fx-cursor: hand;"
        );

        // Import button
        importDataButton = new Button("Import Reports");

        importDataButton.setPrefHeight(40);
        importDataButton.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 7;" +
            "-fx-border-color: #DCE4DC;" +
            "-fx-border-radius: 7;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 0 18px;" +
            "-fx-cursor: hand;"
        );

        // Progress indicator
        dataProgress = new ProgressIndicator();
        dataProgress.setPrefSize(22, 22);
        dataProgress.setVisible(false);
        dataProgress.setManaged(false);

        // Status label
        dataStatus = new Label("Your reports can be backed up or restored here.");
        dataStatus.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 11px;"
        );

        HBox dataButtons = new HBox(
            12,
            exportDataButton,
            importDataButton
        );

        dataButtons.setAlignment(Pos.CENTER_LEFT);

        HBox dataFeedback = new HBox(
            10,
            dataProgress,
            dataStatus
        );

        dataFeedback.setAlignment(Pos.CENTER_LEFT);

        dataCard.getChildren().addAll(
            dataButtons,
            dataFeedback
        );

        exportDataButton.setOnAction(e -> exportReports());
        importDataButton.setOnAction(e -> importReports());

        // Save and reset buttons
        Button resetButton = new Button("Reset to Defaults");

        resetButton.setPrefHeight(42);
        resetButton.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-text-fill: #64776C;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        Button saveButton = new Button("Save Settings");

        saveButton.setPrefHeight(42);
        saveButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 0 18px;" +
            "-fx-cursor: hand;"
        );

        HBox actions = new HBox(12, resetButton, saveButton);
        actions.setAlignment(Pos.CENTER_RIGHT);

        saveButton.setOnAction(e -> saveSettings());

        resetButton.setOnAction(e -> resetSettings());

        content.getChildren().addAll(
            header,
            notificationCard,
            displayCard,
            privacyCard,
            dataCard,
            actions
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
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

        loadSettings();
    }

    private VBox createSettingsCard(
        String titleText,
        String descriptionText
    ) {

        Label title = new Label(titleText);
        title.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label description = new Label(descriptionText);
        description.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox card = new VBox(17);
        card.setPadding(new Insets(23));

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 12;"
        );

        card.getChildren().addAll(title, description);

        return card;
    }

    private CheckBox createCheckBox(
        String text,
        boolean selected
    ) {

        CheckBox checkBox = new CheckBox(text);
        checkBox.setSelected(selected);

        checkBox.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #26352E;"
        );

        return checkBox;
    }

    private VBox createPreferenceRow(
        String titleText,
        String descriptionText,
        ComboBox<String> comboBox
    ) {

        Label title = new Label(titleText);
        title.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        Label description = new Label(descriptionText);
        description.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox information = new VBox(5, title, description);

        HBox row = new HBox(15, information, comboBox);
        row.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(information, Priority.ALWAYS);

        return new VBox(row);
    }

    private void saveSettings() {

        if (AppSession.getCurrentUser() == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        UserPreferences preferences = new UserPreferences();

        preferences.setUserId(
                AppSession.getCurrentUser().getId()
        );

        preferences.setMatchNotifications(
                matchNotifications.isSelected()
        );

        preferences.setClaimNotifications(
                claimNotifications.isSelected()
        );

        preferences.setReportNotifications(
                reportNotifications.isSelected()
        );

        preferences.setEmailNotifications(
                emailNotifications.isSelected()
        );

        preferences.setDateFormat(
                dateFormatBox.getValue()
        );

        preferences.setDashboardLayout(
                dashboardLayoutBox.getValue()
        );

        preferences.setPublicProfile(
                publicProfile.isSelected()
        );

        preferences.setShowEmail(
                showEmail.isSelected()
        );

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() throws Exception {
                return preferencesService.savePreferences(preferences);
            }
        };

        task.setOnSucceeded(e -> {

            if (Boolean.TRUE.equals(task.getValue())) {

                showMessage(
                        "Settings Saved",
                        "Your preferences have been saved successfully."
                );

            } else {

                showMessage(
                        "Save Failed",
                        "Could not save your preferences."
                );
            }
        });

        task.setOnFailed(e -> {

            Throwable error = task.getException();

            showMessage(
                    "Save Failed",
                    error != null
                            ? error.getMessage()
                            : "An error occurred while saving your settings."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void resetSettings() {

        matchNotifications.setSelected(true);
        claimNotifications.setSelected(true);
        reportNotifications.setSelected(true);
        emailNotifications.setSelected(false);

        dateFormatBox.setValue("DD/MM/YYYY");
        dashboardLayoutBox.setValue("Standard");

        publicProfile.setSelected(true);
        showEmail.setSelected(false);

        saveSettings();
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Settings":
                return;

            case "Dashboard":
                DashboardScreen dashboard = new DashboardScreen(stage);
                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lostItems = new LostItemsScreen(stage);
                stage.getScene().setRoot(lostItems.getView());
                break;

            case "Found Items":
                FoundItemsScreen foundItems = new FoundItemsScreen(stage);
                stage.getScene().setRoot(foundItems.getView());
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

            case "Logout":
                LoginScreen loginScreen = new LoginScreen(stage);
                stage.getScene().setRoot(loginScreen.getView());
                break;

            case "Claims Review":
                AdminClaimsScreen adminClaims = new AdminClaimsScreen(stage);
                stage.getScene().setRoot(adminClaims.getView());
                break;

            case "Saved Searches":
                SavedSearchesScreen savedSearches =
                        new SavedSearchesScreen(stage);

                stage.getScene().setRoot(savedSearches.getView());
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

            default:
                showMessage(
                    "Navigation",
                    page + " screen will be implemented soon."
                );
        }
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() {
        return root;
    }

    private void loadSettings() {

        if (AppSession.getCurrentUser() == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        int userId = AppSession.getCurrentUser().getId();

        Task<UserPreferences> task = new Task<>() {

            @Override
            protected UserPreferences call() throws Exception {
                return preferencesService.getPreferences(userId);
            }
        };

        task.setOnSucceeded(e -> {

            UserPreferences preferences = task.getValue();

            matchNotifications.setSelected(
                    preferences.isMatchNotifications()
            );

            claimNotifications.setSelected(
                    preferences.isClaimNotifications()
            );

            reportNotifications.setSelected(
                    preferences.isReportNotifications()
            );

            emailNotifications.setSelected(
                    preferences.isEmailNotifications()
            );

            dateFormatBox.setValue(
                    preferences.getDateFormat()
            );

            dashboardLayoutBox.setValue(
                    preferences.getDashboardLayout()
            );

            publicProfile.setSelected(
                    preferences.isPublicProfile()
            );

            showEmail.setSelected(
                    preferences.isShowEmail()
            );
        });

        task.setOnFailed(e -> {

            Throwable error = task.getException();

            showMessage(
                    "Settings Error",
                    error != null
                            ? error.getMessage()
                            : "Could not load your settings."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void exportReports() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Export Reports");

        fileChooser.setInitialFileName("lost_found_backup.json");

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "JSON Files (*.json)",
                "*.json"
            )
        );

        File file = fileChooser.showSaveDialog(stage);

        if (file == null) {
            return;
        }

        if (!file.getName().toLowerCase().endsWith(".json")) {
            file = new File(file.getParentFile(), file.getName() + ".json");
        }

        File destination = file;

        Task<List<ItemReport>> loadTask = new Task<>() {

            @Override
            protected List<ItemReport> call() throws Exception {

                updateMessage("Loading your reports...");

                return itemReportService.findByReporter(
                    currentUser.getId(),
                    currentUser
                );
            }
        };

        loadTask.setOnSucceeded(e -> {

            JsonExportTask exportTask = new JsonExportTask(
                jsonManager,
                loadTask.getValue(),
                destination.toPath()
            );

            bindDataTask(exportTask);

            exportTask.setOnSucceeded(event -> {

                finishDataOperation();

                showMessage(
                    "Export Successful",
                    "Your reports were exported successfully.\n\n"
                        + destination.getAbsolutePath()
                );
            });

            exportTask.setOnFailed(event -> {

                finishDataOperation();

                showError(
                    "Export Failed",
                    getTaskError(exportTask)
                );
            });

            new Thread(exportTask, "json-export-task").start();
        });

        loadTask.setOnFailed(e -> {

            finishDataOperation();

            showError(
                "Export Failed",
                getTaskError(loadTask)
            );
        });

        bindDataTask(loadTask);

        new Thread(loadTask, "report-export-loader").start();
    }

    private void importReports() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Import Reports");

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "JSON Files (*.json)",
                "*.json"
            )
        );

        File file = fileChooser.showOpenDialog(stage);

        if (file == null) {
            return;
        }

        JsonImportTask importTask = new JsonImportTask(
            jsonManager,
            file.toPath()
        );

        bindDataTask(importTask);

        importTask.setOnSucceeded(e -> {

            List<ItemReport> importedReports = importTask.getValue();

            Task<String> saveTask = new Task<>() {

                @Override
                protected String call() throws Exception {

                    updateMessage("Checking existing reports...");

                    List<ItemReport> existingReports =
                        new ArrayList<>(
                            itemReportService.findByReporter(
                                currentUser.getId(),
                                currentUser
                            )
                        );

                    // Validate the imported file before saving anything.
                    // Existing database duplicates are handled separately below.
                    List<String> validationErrors =
                            jsonValidator.validateReports(importedReports, List.of());

                    if (!validationErrors.isEmpty()) {

                        throw new IllegalArgumentException(
                                "The JSON file contains invalid data:\n\n" +
                                String.join("\n", validationErrors)
                        );
                    }

                    int imported = 0;
                    int skipped = 0;

                    for (int i = 0; i < importedReports.size(); i++) {

                        if (isCancelled()) {
                            break;
                        }

                        ItemReport report = importedReports.get(i);

                        updateMessage(
                            "Importing report " + (i + 1)
                                + " of " + importedReports.size()
                        );

                        if (isDuplicate(report, existingReports)) {
                            skipped++;
                            continue;
                        }

                        try {

                            itemReportService.createReport(
                                report,
                                currentUser
                            );

                            existingReports.add(report);
                            imported++;

                        } catch (IllegalArgumentException ex) {

                            // Skip invalid reports and continue.
                            skipped++;
                        }

                        updateProgress(
                            i + 1,
                            importedReports.size()
                        );
                    }

                    return "Successfully imported: " + imported
                        + "\nSkipped: " + skipped;
                }
            };

            bindDataTask(saveTask);

            saveTask.setOnSucceeded(event -> {

                finishDataOperation();

                showMessage(
                    "Import Completed",
                    saveTask.getValue()
                );
            });

            saveTask.setOnFailed(event -> {

                finishDataOperation();

                showError(
                    "Import Failed",
                    getTaskError(saveTask)
                );
            });

            new Thread(saveTask, "json-import-save-task").start();
        });

        importTask.setOnFailed(e -> {

            finishDataOperation();

            showError(
                "Import Failed",
                getTaskError(importTask)
            );
        });

        new Thread(importTask, "json-import-task").start();
    }

    private boolean isDuplicate(
            ItemReport candidate,
            List<ItemReport> existingReports) {

        return existingReports.stream().anyMatch(existing ->

            existing.getReportType() == candidate.getReportType()

            && Objects.equals(
                existing.getTitle().trim().toLowerCase(),
                candidate.getTitle().trim().toLowerCase()
            )

            && existing.getCategory().getId()
                == candidate.getCategory().getId()

            && Objects.equals(
                existing.getItemDate(),
                candidate.getItemDate()
            )

            && Objects.equals(
                existing.getLocation().trim().toLowerCase(),
                candidate.getLocation().trim().toLowerCase()
            )
        );
    }

    private void bindDataTask(Task<?> task) {

        exportDataButton.setDisable(true);
        importDataButton.setDisable(true);

        dataProgress.setVisible(true);
        dataProgress.setManaged(true);

        dataProgress.progressProperty().unbind();
        dataProgress.progressProperty().bind(
            task.progressProperty()
        );

        dataStatus.textProperty().unbind();
        dataStatus.textProperty().bind(
            task.messageProperty()
        );
    }

    private void finishDataOperation() {

        dataProgress.progressProperty().unbind();
        dataStatus.textProperty().unbind();

        dataProgress.setVisible(false);
        dataProgress.setManaged(false);

        exportDataButton.setDisable(false);
        importDataButton.setDisable(false);

        dataStatus.setText(
            "Your reports can be backed up or restored here."
        );
    }

    private String getTaskError(Task<?> task) {

        Throwable error = task.getException();

        return error == null
            ? "An unexpected error occurred."
            : error.getMessage();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
