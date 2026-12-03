
package com.smartlostfound.ui;

import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import com.smartlostfound.app.MainApp;
import com.smartlostfound.model.UserPreferences;
import com.smartlostfound.service.UserPreferencesService;

import javafx.concurrent.Task;

import java.io.File;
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
import javafx.geometry.NodeOrientation;
import com.smartlostfound.util.LanguageManager;
import com.smartlostfound.util.AppDialog;

public class SettingsScreen {

    private Stage stage;
    private BorderPane root;

    private CheckBox matchNotifications;
    private CheckBox claimNotifications;
    private CheckBox reportNotifications;
    private CheckBox emailNotifications;

    private ComboBox<String> dateFormatBox;
    private ComboBox<String> dashboardLayoutBox;
    private ComboBox<String> languageBox;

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
        root.getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm()
        );
        root.setStyle("-fx-background-color: #F5F3EC;");

        root.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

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
        Label title = new Label(LanguageManager.get("settings.title"));
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            LanguageManager.get("settings.subtitle")
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Notification settings
        VBox notificationCard = createSettingsCard(
            LanguageManager.get("settings.notifications"),
           LanguageManager.get("settings.notifications.description")
        );

        matchNotifications = createCheckBox(
            LanguageManager.get("settings.matches"),
            true
        );

        claimNotifications = createCheckBox(
            LanguageManager.get("settings.claims"),
            true
        );

        reportNotifications = createCheckBox(
            LanguageManager.get("settings.reports"),
            true
        );

        emailNotifications = createCheckBox(
            LanguageManager.get("settings.emailNotifications"),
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
            LanguageManager.get("settings.display"),
            LanguageManager.get("settings.display.description")
        );

        dateFormatBox = new ComboBox<>();
        dateFormatBox.getItems().addAll(
            "DD/MM/YYYY",
            "MM/DD/YYYY",
            "YYYY-MM-DD"
        );

        dateFormatBox.setValue("DD/MM/YYYY");
        dateFormatBox.setPrefWidth(210);
        dateFormatBox.setPrefHeight(42);
        dateFormatBox.setMinWidth(180);
        dateFormatBox.getStyleClass().add("filter-combo");


        dashboardLayoutBox = new ComboBox<>();
        dashboardLayoutBox.getItems().addAll(
            "Standard",
            "Compact"
        );

        dashboardLayoutBox.setValue("Standard");
        dashboardLayoutBox.setPrefWidth(200);
        dashboardLayoutBox.setPrefHeight(40);
        dashboardLayoutBox.getStyleClass().add("filter-combo");

        languageBox = new ComboBox<>();
        languageBox.getItems().setAll(
            LanguageManager.get("language.english"),
            LanguageManager.get("language.arabic")
        );

        languageBox.setValue(
            LanguageManager.isArabic()
                ? LanguageManager.get("language.arabic")
                : LanguageManager.get("language.english")
        );
        languageBox.setPrefWidth(200);
        languageBox.setPrefHeight(40);
        languageBox.getStyleClass().add("filter-combo");

        displayCard.getChildren().addAll(
            createPreferenceRow(
                LanguageManager.get("settings.dateFormat"),
                LanguageManager.get("settings.dateFormat.description"),
                dateFormatBox
            ),
            createPreferenceRow(
                LanguageManager.get("settings.dashboardLayout"),
                LanguageManager.get("settings.dashboardLayout.description"),
                dashboardLayoutBox
            ),
            createPreferenceRow(
                LanguageManager.get("settings.language"),
                LanguageManager.get("settings.language.description"),
                languageBox
            )
        );

        // Privacy settings
        VBox privacyCard = createSettingsCard(
            LanguageManager.get("settings.privacy"),
            LanguageManager.get("settings.privacy.description")
        );

        publicProfile = createCheckBox(
            LanguageManager.get("settings.publicProfile"),
            true
        );

        showEmail = createCheckBox(
            LanguageManager.get("settings.showEmail"),
            false
        );

        privacyCard.getChildren().addAll(
            publicProfile,
            showEmail
        );

        // Data Management
        VBox dataCard = createSettingsCard(
            LanguageManager.get("settings.dataManagement"),
            LanguageManager.get("settings.dataManagement.description")
        );

        // Export button
        exportDataButton = new Button(LanguageManager.get("settings.export"));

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
        importDataButton = new Button(LanguageManager.get("settings.import"));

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
        dataStatus = new Label(LanguageManager.get("settings.dataStatus"));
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
        Button resetButton = new Button(LanguageManager.get("settings.reset"));

        resetButton.setPrefHeight(42);
        resetButton.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-text-fill: #64776C;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        Button saveButton = new Button(LanguageManager.get("settings.save"));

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
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("app-scroll-pane");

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
            showMessage(
                LanguageManager.get("settings.sessionError"),
                LanguageManager.get("settings.loginAgain")
            );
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

        preferences.setLanguage(
            languageBox.getSelectionModel().getSelectedIndex() == 1
                ? "ar"
                : "en"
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

                // Save the selected language locally for the next app launch.
                MainApp.saveLastUsedLanguage(preferences.getLanguage());

                // Apply the newly saved language.
                LanguageManager.setLanguage(preferences.getLanguage());

                // Recreate SettingsScreen using the selected language.
                SettingsScreen updatedScreen = new SettingsScreen(stage);

                stage.getScene().setRoot(updatedScreen.getView());

            } else {

                showMessage(
                    LanguageManager.get("settings.saveFailed"),
                    LanguageManager.get("settings.saveError")
                );
            }
        });

        task.setOnFailed(e -> {

            Throwable error = task.getException();

            showMessage(
                    "Save Failed",
                    error != null
                            ? error.getMessage()
                            : LanguageManager.get("settings.saveUnexpectedError")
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
        languageBox.getSelectionModel().select(0);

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
                    LanguageManager.get("settings.navigation"),
                    page + " " + LanguageManager.get("settings.screenComingSoon")
                );
        }
    }

    private void showMessage(String title, String message) {
        AppDialog.showInfo(title, message);
    }

    public BorderPane getView() {
        return root;
    }

    private void loadSettings() {

        if (AppSession.getCurrentUser() == null) {
            showMessage(
                LanguageManager.get("settings.sessionError"),
                LanguageManager.get("settings.loginAgain")
            );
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

            String previousLanguage = LanguageManager.getCurrentLanguage();

            LanguageManager.setLanguage(preferences.getLanguage());

            if (!previousLanguage.equals(LanguageManager.getCurrentLanguage())) {

                SettingsScreen translatedScreen = new SettingsScreen(stage);

                stage.getScene().setRoot(translatedScreen.getView());

                return;
            }

            root.setNodeOrientation(
                LanguageManager.isArabic()
                    ? NodeOrientation.RIGHT_TO_LEFT
                    : NodeOrientation.LEFT_TO_RIGHT
            );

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

            languageBox.getSelectionModel().select(
                "ar".equals(preferences.getLanguage()) ? 1 : 0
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
                LanguageManager.get("settings.settingsError"),
                error != null
                    ? error.getMessage()
                    : LanguageManager.get("settings.loadError")
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void exportReports() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                LanguageManager.get("settings.sessionError"),
                LanguageManager.get("settings.loginAgain")
            );
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle(LanguageManager.get("settings.exportTitle"));

        fileChooser.setInitialFileName("lost_found_backup.json");

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                LanguageManager.get("settings.jsonFiles"),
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

                updateMessage(LanguageManager.get("settings.loadingReports"));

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
                    LanguageManager.get("settings.exportSuccess"),
                    LanguageManager.get("settings.exportMessage") + "\n\n"
                        + destination.getAbsolutePath()
                );
            });

            exportTask.setOnFailed(event -> {

                finishDataOperation();

                showError(
                    LanguageManager.get("settings.exportFailed"),
                    getTaskError(exportTask)
                );
            });

            new Thread(exportTask, "json-export-task").start();
        });

        loadTask.setOnFailed(e -> {

            finishDataOperation();

            showError(
                LanguageManager.get("settings.exportFailed"),
                getTaskError(loadTask)
            );
        });

        bindDataTask(loadTask);

        new Thread(loadTask, "report-export-loader").start();
    }

    private void importReports() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                LanguageManager.get("settings.sessionError"),
                LanguageManager.get("settings.loginAgain")
            );
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle(LanguageManager.get("settings.importTitle"));

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                LanguageManager.get("settings.jsonFiles"),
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

                    updateMessage(LanguageManager.get("settings.checkingReports"));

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
                            LanguageManager.get("settings.invalidJson") + "\n\n" +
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
                            java.text.MessageFormat.format(
                                LanguageManager.get("settings.importingReport"),
                                i + 1,
                                importedReports.size()
                            )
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

                    return java.text.MessageFormat.format(
                        LanguageManager.get("settings.importSuccess"),
                        imported,
                        skipped
                    );
                }
            };

            bindDataTask(saveTask);

            saveTask.setOnSucceeded(event -> {

                finishDataOperation();

                showMessage(
                    LanguageManager.get("settings.importCompleted"),
                    saveTask.getValue()
                );
            });

            saveTask.setOnFailed(event -> {

                finishDataOperation();

                showError(
                  LanguageManager.get("settings.importFailed"),
                    getTaskError(saveTask)
                );
            });

            new Thread(saveTask, "json-import-save-task").start();
        });

        importTask.setOnFailed(e -> {

            finishDataOperation();

            showError(
                LanguageManager.get("settings.importFailed"),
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
            LanguageManager.get("settings.dataStatus")
        );
    }

    private String getTaskError(Task<?> task) {

        Throwable error = task.getException();

        return error == null
            ? LanguageManager.get("settings.unexpectedError")
            : error.getMessage();
    }

    private void showError(String title, String message) {
        AppDialog.showError(title, message);
    }
}
