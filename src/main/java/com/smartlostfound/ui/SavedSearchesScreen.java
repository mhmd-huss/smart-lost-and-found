package com.smartlostfound.ui;

import java.util.List;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.SavedSearch;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ReportType;
import com.smartlostfound.service.SavedSearchService;
import com.smartlostfound.util.KeyboardNavigation;
import com.smartlostfound.util.LanguageManager;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SavedSearchesScreen {

    private final Stage stage;
    private BorderPane root;
    private VBox searchesContainer;

    private final SavedSearchService savedSearchService =
            new SavedSearchService();

    public SavedSearchesScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");
        root.setNodeOrientation(
                LanguageManager.isArabic()
                        ? NodeOrientation.RIGHT_TO_LEFT
                        : NodeOrientation.LEFT_TO_RIGHT
        );

        Sidebar sidebar = new Sidebar(
                "Saved Searches",
                this::handleNavigation
        );

        root.setLeft(sidebar);

        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));

        Label title = new Label(
                LanguageManager.get("savedSearches.title")
        );
        title.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
                LanguageManager.get("savedSearches.subtitle")
        );
        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #78877F;"
        );

        searchesContainer = new VBox(15);

        content.getChildren().addAll(
                title,
                subtitle,
                searchesContainer
        );

        ScrollPane scrollPane = new ScrollPane(content);

        // Use the shared application scrollbar styling.
        scrollPane.getStyleClass().add("app-scroll-pane");

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setStyle(
                "-fx-background: #F5F3EC;" +
                "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        KeyboardNavigation.enable(
                root,
                List.copyOf(sidebar.getNavigationButtons())
        );

        loadSavedSearches();
    }

    private void loadSavedSearches() {

        searchesContainer.getChildren().clear();

        Label loading = new Label(
                LanguageManager.get("savedSearches.loading")
        );
        loading.setStyle("-fx-text-fill: #78877F;");

        searchesContainer.getChildren().add(loading);

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                    LanguageManager.get("savedSearches.sessionError"),
                    LanguageManager.get("savedSearches.loginAgain")
            );
            return;
        }

        Task<List<SavedSearch>> task = new Task<>() {

            @Override
            protected List<SavedSearch> call() throws Exception {
                return savedSearchService.getSavedSearches(currentUser);
            }
        };

        task.setOnSucceeded(event -> {

            searchesContainer.getChildren().clear();

            List<SavedSearch> searches = task.getValue();

            if (searches == null || searches.isEmpty()) {
                Label empty = new Label(
                        LanguageManager.get("savedSearches.empty")
                );
                empty.setStyle(
                        "-fx-font-size: 13px;" +
                        "-fx-text-fill: #78877F;" +
                        "-fx-padding: 20px;"
                );
                searchesContainer.getChildren().add(empty);
                return;
            }

            for (SavedSearch search : searches) {
                searchesContainer.getChildren().add(
                        createSearchCard(search)
                );
            }
        });

        task.setOnFailed(event -> {
            searchesContainer.getChildren().clear();
            task.getException().printStackTrace();

            showMessage(
                    LanguageManager.get("savedSearches.loadingFailed"),
                    LanguageManager.get("savedSearches.loadError")
            );
        });

        Thread thread = new Thread(task, "saved-searches-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private VBox createSearchCard(SavedSearch search) {

        // Saved search names and keywords are user-entered data;
        // they are intentionally displayed without translation.
        Label name = new Label(search.getName());
        name.setWrapText(true);
        name.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label type = new Label(
                search.getReportType() == ReportType.LOST
                        ? LanguageManager.get("savedSearches.lostItems")
                        : LanguageManager.get("savedSearches.foundItems")
        );

        type.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 5 9;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        String keyword = search.getKeyword() == null
                || search.getKeyword().isBlank()
                ? LanguageManager.get("savedSearches.noKeyword")
                : search.getKeyword();

        String status = search.getStatus() == null
                ? LanguageManager.get("savedSearches.allStatuses")
                : formatSavedStatus(search.getStatus().name());

        String category = search.getCategoryId() == null
                ? LanguageManager.get("savedSearches.allCategories")
                : LanguageManager.get("savedSearches.categoryId")
                        + ": " + search.getCategoryId();

        Label details = new Label(
                LanguageManager.get("savedSearches.keyword") + ": " + keyword +
                "     |     " +
                LanguageManager.get("savedSearches.category") + ": " + category +
                "     |     " +
                LanguageManager.get("savedSearches.status") + ": " + status
        );

        details.setWrapText(true);
        details.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;"
        );

        Button applyButton = new Button(
                LanguageManager.get("savedSearches.applySearch")
        );
        applyButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 9 15;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
        );

        applyButton.setOnAction(e -> applySearch(search));

        Button deleteButton = new Button(
                LanguageManager.get("savedSearches.delete")
        );
        deleteButton.setStyle(
                "-fx-background-color: #FCEEEE;" +
                "-fx-text-fill: #B54747;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 9 15;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;"
        );

        deleteButton.setOnAction(e -> deleteSearch(search));

        HBox buttons = new HBox(10, applyButton, deleteButton);
        buttons.setAlignment(
                LanguageManager.isArabic()
                        ? Pos.CENTER_LEFT
                        : Pos.CENTER_RIGHT
        );

        HBox heading = new HBox(12, name, type);
        heading.setAlignment(
                LanguageManager.isArabic()
                        ? Pos.CENTER_RIGHT
                        : Pos.CENTER_LEFT
        );
        HBox.setHgrow(name, Priority.ALWAYS);

        VBox card = new VBox(13, heading, details, buttons);
        card.setNodeOrientation(
                LanguageManager.isArabic()
                        ? NodeOrientation.RIGHT_TO_LEFT
                        : NodeOrientation.LEFT_TO_RIGHT
        );
        card.setPadding(new Insets(20));
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 10;"
        );

        return card;
    }

    private String formatSavedStatus(String status) {

        if (status == null || status.isBlank()) {
            return LanguageManager.get("savedSearches.allStatuses");
        }

        String normalized = status.trim().toUpperCase();

        if (!LanguageManager.isArabic()) {
            return normalized.replace("_", " ");
        }

        return switch (normalized) {
            case "PENDING" -> LanguageManager.get("savedSearches.statusPending");
            case "UNDER_REVIEW" -> LanguageManager.get("savedSearches.statusUnderReview");
            case "APPROVED" -> LanguageManager.get("savedSearches.statusApproved");
            case "REJECTED" -> LanguageManager.get("savedSearches.statusRejected");
            case "RETURNED" -> LanguageManager.get("savedSearches.statusReturned");
            case "LOST" -> LanguageManager.get("savedSearches.statusLost");
            case "FOUND" -> LanguageManager.get("savedSearches.statusFound");
            default -> status.replace("_", " ");
        };
    }

    private void applySearch(SavedSearch search) {

        if (search.getReportType() == ReportType.LOST) {
            LostItemsScreen screen =
                    new LostItemsScreen(stage, search);

            stage.getScene().setRoot(screen.getView());

        } else {
            FoundItemsScreen screen =
                    new FoundItemsScreen(stage, search);

            stage.getScene().setRoot(screen.getView());
        }
    }

    private void deleteSearch(SavedSearch search) {

        User currentUser = AppSession.getCurrentUser();

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() throws Exception {
                return savedSearchService.deleteSavedSearch(
                        search.getId(),
                        currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            if (Boolean.TRUE.equals(task.getValue())) {
                loadSavedSearches();
            } else {
                showMessage(
                        LanguageManager.get("savedSearches.deleteFailed"),
                        LanguageManager.get("savedSearches.deleteError")
                );
            }
        });

        task.setOnFailed(event -> {
            showMessage(
                    LanguageManager.get("savedSearches.deleteFailed"),
                    LanguageManager.get("savedSearches.deleteOperationError")
            );
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task, "delete-saved-search");
        thread.setDaemon(true);
        thread.start();
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Saved Searches":
                return;

            case "Dashboard":
                DashboardScreen dashboard = new DashboardScreen(stage);
                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lost = new LostItemsScreen(stage);
                stage.getScene().setRoot(lost.getView());
                break;

            case "Found Items":
                FoundItemsScreen found = new FoundItemsScreen(stage);
                stage.getScene().setRoot(found.getView());
                break;

            case "Favorites":
                FavoritesScreen favorites = new FavoritesScreen(stage);
                stage.getScene().setRoot(favorites.getView());
                break;

            case "Logout":
                LoginScreen login = new LoginScreen(stage);
                stage.getScene().setRoot(login.getView());
                break;

            case "Potential Matches":
                PotentialMatchesScreen matchesScreen =
                        new PotentialMatchesScreen(stage);

                stage.getScene().setRoot(matchesScreen.getView());
                break;

            default:
                showMessage(
                        LanguageManager.get("savedSearches.navigation"),
                        LanguageManager.get("savedSearches.screenComingSoon")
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
}
