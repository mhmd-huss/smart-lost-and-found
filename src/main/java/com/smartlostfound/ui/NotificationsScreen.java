
package com.smartlostfound.ui;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.Notification;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.NotificationType;
import com.smartlostfound.service.NotificationService;
import com.smartlostfound.util.KeyboardNavigation;
import com.smartlostfound.util.LanguageManager;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class NotificationsScreen {

    private final Stage stage;
    private final NotificationService notificationService =
        new NotificationService();

    private BorderPane root;

    private TextField searchField;
    private ComboBox<String> typeFilter;

    private VBox notificationsContainer;

    private Label unreadCountLabel;
    private Button markAllButton;

    private List<Notification> notifications = new ArrayList<>();

    public NotificationsScreen(Stage stage) {

        this.stage = stage;
        createUI();
    }

    // =========================================
    // CREATE UI
    // =========================================

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");
        root.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Notifications",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label(
            LanguageManager.get("notifications.title")
        );

        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            LanguageManager.get("notifications.subtitle")
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Summary
        unreadCountLabel = new Label(
            LanguageManager.get("notifications.loading")
        );

        unreadCountLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #245747;"
        );

        markAllButton = new Button(
            LanguageManager.get("notifications.markAll")
        );

        markAllButton.setPrefHeight(36);

        markAllButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        markAllButton.setOnAction(e -> markAllAsRead());

        HBox summary = new HBox(
            15,
            unreadCountLabel,
            markAllButton
        );

        summary.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(
            unreadCountLabel,
            Priority.ALWAYS
        );

        // Search
        searchField = new TextField();

        searchField.setPromptText(
            LanguageManager.get("notifications.searchPrompt")
        );

        searchField.setPrefHeight(42);

        searchField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 7;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 7;" +
            "-fx-padding: 0 12px;" +
            "-fx-font-size: 12px;"
        );

        // Type filter
        typeFilter = new ComboBox<>();

        typeFilter.getItems().addAll(
            LanguageManager.get("notifications.all"),
            LanguageManager.get("notifications.matches"),
            LanguageManager.get("notifications.claims"),
            LanguageManager.get("notifications.reports"),
            LanguageManager.get("notifications.system")
        );

        typeFilter.setValue(
            LanguageManager.get("notifications.all")
        );

        typeFilter.setPrefHeight(42);

        HBox filters = new HBox(
            12,
            searchField,
            typeFilter
        );

        filters.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Notifications list
        notificationsContainer = new VBox(12);

        VBox mainContent = new VBox(
            22,
            header,
            summary,
            filters,
            notificationsContainer
        );

        content.getChildren().add(mainContent);

        // ScrollPane
        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        // Listeners
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) -> filterNotifications()
        );

        typeFilter.valueProperty().addListener(
            (observable, oldValue, newValue) -> filterNotifications()
        );

        // Keyboard navigation
        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );

        // Load real notifications
        loadNotifications();
    }

    // =========================================
    // LOAD NOTIFICATIONS
    // =========================================

    private void loadNotifications() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null || !currentUser.isActive()) {

            showError(
                LanguageManager.get("notifications.sessionError"),
                LanguageManager.get("notifications.loginAgain")
            );

            return;
        }

        notificationsContainer.getChildren().clear();

        Label loadingLabel = new Label(
            LanguageManager.get("notifications.loading")
        );

        loadingLabel.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 20px;"
        );

        notificationsContainer.getChildren().add(loadingLabel);

        Task<List<Notification>> task = new Task<>() {

            @Override
            protected List<Notification> call() throws Exception {

                return notificationService.getNotifications(
                    currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            notifications = task.getValue();

            if (notifications == null) {
                notifications = new ArrayList<>();
            }

            updateUnreadCount();
            filterNotifications();
        });

        task.setOnFailed(event -> {

            notifications.clear();

            updateUnreadCount();

            notificationsContainer.getChildren().clear();

            Label errorLabel = new Label(
                LanguageManager.get("notifications.loadError")
            );

            errorLabel.setStyle(
                "-fx-text-fill: #B45B50;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
            );

            notificationsContainer.getChildren().add(errorLabel);

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(
            task,
            "notifications-loader"
        );

        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // UPDATE UNREAD COUNT
    // =========================================

    private void updateUnreadCount() {

        long unread = notifications.stream()
            .filter(notification -> !notification.isRead())
            .count();

        unreadCountLabel.setText(
            java.text.MessageFormat.format(
                LanguageManager.get("notifications.unreadCount"),
                unread
            )
        );

        markAllButton.setDisable(unread == 0);
    }

    // =========================================
    // FILTER NOTIFICATIONS
    // =========================================

    private void filterNotifications() {

        notificationsContainer.getChildren().clear();

        String searchText = searchField.getText() == null
            ? ""
            : searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedType = typeFilter.getValue();

        int resultCount = 0;

        for (Notification notification : notifications) {

            // Notification content is user/system data.
            // Keep it unchanged; only translate interface labels.
            String title = safeText(notification.getTitle());
            String message = safeText(notification.getMessage());

            boolean matchesSearch =
                title.toLowerCase(Locale.ROOT).contains(searchText)
                || message.toLowerCase(Locale.ROOT).contains(searchText);

            boolean matchesType = matchesSelectedType(
                notification.getType(),
                selectedType
            );

            if (matchesSearch && matchesType) {

                notificationsContainer.getChildren().add(
                    createNotificationCard(notification)
                );

                resultCount++;
            }
        }

        if (resultCount == 0) {

            Label emptyMessage = new Label(
                notifications.isEmpty()
                    ? LanguageManager.get("notifications.empty")
                    : LanguageManager.get("notifications.noMatches")
            );

            emptyMessage.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
            );

            notificationsContainer.getChildren().add(emptyMessage);
        }

        updateUnreadCount();
    }

    private boolean matchesSelectedType(
        NotificationType notificationType,
        String selectedType
    ) {

        if (selectedType == null
                || selectedType.equals(
                    LanguageManager.get("notifications.all")
                )) {

            return true;
        }

        if (notificationType == null) {
            return selectedType.equals(
                LanguageManager.get("notifications.system")
            );
        }

        return switch (notificationType) {
            case MATCH -> selectedType.equals(
                LanguageManager.get("notifications.matches")
            );

            case CLAIM -> selectedType.equals(
                LanguageManager.get("notifications.claims")
            );

            case REPORT -> selectedType.equals(
                LanguageManager.get("notifications.reports")
            );

            case SYSTEM -> selectedType.equals(
                LanguageManager.get("notifications.system")
            );
        };
    }

    // =========================================
    // CREATE NOTIFICATION CARD
    // =========================================

    private VBox createNotificationCard(Notification notification) {

        VBox card = new VBox(10);

        card.setPadding(new Insets(18));

        card.setStyle(
            "-fx-background-color: " +
            (notification.isRead() ? "white" : "#F7FAF7") + ";" +
            "-fx-background-radius: 9;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 9;"
        );

        // Title
        Label title = new Label(
            safeText(notification.getTitle())
        );

        title.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        // Message
        Label message = new Label(
            safeText(notification.getMessage())
        );

        message.setWrapText(true);

        message.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #64776C;"
        );

        // Type
        String notificationType =
            formatType(notification.getType());

        Label type = new Label(notificationType);

        type.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 5 9;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;"
        );

        // Date
        String dateText;

        if (notification.getCreatedAt() == null) {

            dateText = LanguageManager.get(
                "notifications.unknownDate"
            );

        } else {

            Locale locale = Locale.forLanguageTag(
                LanguageManager.getCurrentLanguage()
            );

            String datePattern = LanguageManager.isArabic()
                ? "d MMMM yyyy، hh:mm a"
                : "MMMM d, yyyy 'at' hh:mm a";

            dateText = notification.getCreatedAt().format(
                DateTimeFormatter.ofPattern(datePattern, locale)
            );
        }

        Label date = new Label(dateText);

        date.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-text-fill: #78877F;"
        );

        // Read status
        Label readStatus = new Label(
            notification.isRead()
                ? LanguageManager.get("notifications.read")
                : LanguageManager.get("notifications.unread")
        );

        readStatus.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " +
            (notification.isRead() ? "#78877F" : "#245747") + ";"
        );

        // Mark as read
        Button markReadButton = new Button(
            notification.isRead()
                ? LanguageManager.get("notifications.read")
                : LanguageManager.get("notifications.markAsRead")
        );

        markReadButton.setDisable(notification.isRead());

        markReadButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 10px;" +
            "-fx-cursor: hand;"
        );

        markReadButton.setOnAction(e ->
            markAsRead(notification)
        );

        // Delete
        Button deleteButton = new Button(
            LanguageManager.get("notifications.delete")
        );

        deleteButton.setStyle(
            "-fx-background-color: #FCEBE8;" +
            "-fx-text-fill: #A34C43;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 10px;" +
            "-fx-cursor: hand;"
        );

        deleteButton.setOnAction(e ->
            deleteNotification(notification)
        );

        HBox bottom = new HBox(
            12,
            type,
            date,
            readStatus,
            markReadButton,
            deleteButton
        );

        bottom.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(date, Priority.ALWAYS);

        card.getChildren().addAll(
            title,
            message,
            bottom
        );

        return card;
    }

    // =========================================
    // MARK ONE NOTIFICATION AS READ
    // =========================================

    private void markAsRead(Notification notification) {

        if (notification == null || notification.isRead()) {
            return;
        }

        runNotificationAction(
            LanguageManager.get("notifications.markingRead"),
            notification,
            (id, user) ->
                notificationService.markAsRead(id, user)
        );
    }

    // =========================================
    // MARK ALL AS READ
    // =========================================

    private void markAllAsRead() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            return;
        }

        markAllButton.setDisable(true);

        markAllButton.setText(
            LanguageManager.get("notifications.updating")
        );

        Task<Integer> task = new Task<>() {

            @Override
            protected Integer call() throws Exception {

                return notificationService.markAllAsRead(
                    currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            markAllButton.setText(
                LanguageManager.get("notifications.markAll")
            );

            loadNotifications();
        });

        task.setOnFailed(event -> {

            markAllButton.setText(
                LanguageManager.get("notifications.markAll")
            );

            task.getException().printStackTrace();

            showError(
                LanguageManager.get("notifications.updateFailed"),
                LanguageManager.get("notifications.markAllError")
            );

            updateUnreadCount();
        });

        Thread thread = new Thread(
            task,
            "mark-all-notifications"
        );

        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // DELETE NOTIFICATION
    // =========================================

    private void deleteNotification(Notification notification) {

        if (notification == null) {
            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle(
            LanguageManager.get("notifications.deleteTitle")
        );

        confirmation.setHeaderText(
            LanguageManager.get("notifications.deleteHeader")
        );

        confirmation.setContentText(
            LanguageManager.get("notifications.deleteConfirmation")
        );

        if (confirmation.showAndWait().isEmpty()
                || confirmation.getResult().getButtonData()
                    != javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {

            return;
        }

        runNotificationAction(
            LanguageManager.get("notifications.deleting"),
            notification,
            (id, user) ->
                notificationService.deleteNotification(id, user)
        );
    }

    // =========================================
    // COMMON BACKGROUND ACTION
    // =========================================

    private void runNotificationAction(
        String progressMessage,
        Notification notification,
        NotificationOperation operation
    ) {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {

            showError(
                LanguageManager.get("notifications.sessionError"),
                LanguageManager.get("notifications.loginAgain")
            );

            return;
        }

        notificationsContainer.setDisable(true);

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() throws Exception {

                return operation.execute(
                    notification.getId(),
                    currentUser
                );
            }
        };

        unreadCountLabel.setText(progressMessage);

        task.setOnSucceeded(event -> {

            notificationsContainer.setDisable(false);

            if (Boolean.TRUE.equals(task.getValue())) {

                loadNotifications();

            } else {

                showError(
                    LanguageManager.get("notifications.operationFailed"),
                    LanguageManager.get("notifications.couldNotUpdate")
                );

                loadNotifications();
            }
        });

        task.setOnFailed(event -> {

            notificationsContainer.setDisable(false);

            task.getException().printStackTrace();

            showError(
                LanguageManager.get("notifications.operationFailed"),
                LanguageManager.get("notifications.updateError")
            );

            loadNotifications();
        });

        Thread thread = new Thread(
            task,
            "notification-action"
        );

        thread.setDaemon(true);
        thread.start();
    }

    @FunctionalInterface
    private interface NotificationOperation {

        boolean execute(
            int notificationId,
            User currentUser
        ) throws Exception;
    }

    // =========================================
    // TYPE FORMATTING
    // =========================================

    private String formatType(NotificationType type) {

        if (type == null) {
            return LanguageManager.get("notifications.system");
        }

        return switch (type) {
            case MATCH ->
                LanguageManager.get("notifications.matches");

            case CLAIM ->
                LanguageManager.get("notifications.claims");

            case REPORT ->
                LanguageManager.get("notifications.reports");

            case SYSTEM ->
                LanguageManager.get("notifications.system");
        };
    }

    // =========================================
    // NAVIGATION
    // =========================================

    private void handleNavigation(String page) {

        switch (page) {

            case "Notifications":
                return;

            case "Dashboard":
                DashboardScreen dashboard =
                    new DashboardScreen(stage);

                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lostItems =
                    new LostItemsScreen(stage);

                stage.getScene().setRoot(lostItems.getView());
                break;

            case "Found Items":
                FoundItemsScreen foundItems =
                    new FoundItemsScreen(stage);

                stage.getScene().setRoot(foundItems.getView());
                break;

            case "Report Item":
                ReportItemScreen reportScreen =
                    new ReportItemScreen(stage);

                stage.getScene().setRoot(reportScreen.getView());
                break;

            case "Claims":
                ClaimsScreen claimsScreen =
                    new ClaimsScreen(stage);

                stage.getScene().setRoot(claimsScreen.getView());
                break;

            case "Claims Review":
                AdminClaimsScreen adminClaims =
                    new AdminClaimsScreen(stage);

                stage.getScene().setRoot(adminClaims.getView());
                break;

            case "Profile":
                ProfileScreen profile =
                    new ProfileScreen(stage);

                stage.getScene().setRoot(profile.getView());
                break;

            case "Settings":
                SettingsScreen settings =
                    new SettingsScreen(stage);

                stage.getScene().setRoot(settings.getView());
                break;

            case "Logout":
                LoginScreen login =
                    new LoginScreen(stage);

                stage.getScene().setRoot(login.getView());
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
                FavoritesScreen favorites =
                    new FavoritesScreen(stage);

                stage.getScene().setRoot(favorites.getView());
                break;

            default:
                showMessage(
                    LanguageManager.get("notifications.navigation"),
                    page + " " +
                        LanguageManager.get("notifications.comingSoon")
                );
        }
    }

    // =========================================
    // HELPERS
    // =========================================

    private String safeText(String value) {

        return value == null || value.isBlank()
            ? LanguageManager.get("notifications.notSpecified")
            : value;
    }

    private void showMessage(
        String title,
        String message
    ) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(
        String title,
        String message
    ) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public BorderPane getView() {
        return root;
    }
}
