
package com.smartlostfound.ui;

import java.util.List;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.User;
import com.smartlostfound.service.FavoriteReportService;
import com.smartlostfound.util.KeyboardNavigation;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FavoritesScreen {

    private final Stage stage;
    private BorderPane root;

    private final FavoriteReportService favoriteService =
            new FavoriteReportService();

    private FlowPane favoritesContainer;
    private Label countLabel;

    public FavoritesScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        Sidebar sidebar = new Sidebar(
            "Favorites",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));

        Label title = new Label("Favorite Reports");
        title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Keep the reports you are interested in close at hand."
        );
        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        countLabel = new Label("Loading favorites...");
        countLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        favoritesContainer = new FlowPane();
        favoritesContainer.setHgap(18);
        favoritesContainer.setVgap(18);
        favoritesContainer.setPadding(new Insets(5, 0, 15, 0));

        ScrollPane scrollPane = new ScrollPane(favoritesContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        content.getChildren().addAll(
            header,
            countLabel,
            scrollPane
        );

        root.setCenter(content);

        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );

        loadFavorites();
    }

    private void loadFavorites() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                "Session Error",
                "Please log in to view your favorite reports."
            );
            return;
        }

        Task<List<ItemReport>> task = new Task<>() {
            @Override
            protected List<ItemReport> call() throws Exception {
                return favoriteService.getFavoriteReports(currentUser);
            }
        };

        task.setOnSucceeded(event -> displayFavorites(task.getValue()));

        task.setOnFailed(event -> {
            countLabel.setText("Could not load favorite reports.");

            Throwable error = task.getException();
            if (error != null) {
                error.printStackTrace();
            }

            showMessage(
                "Loading Failed",
                "Could not load your favorite reports."
            );
        });

        Thread thread = new Thread(task, "favorites-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private void displayFavorites(List<ItemReport> reports) {

        favoritesContainer.getChildren().clear();

        if (reports == null || reports.isEmpty()) {
            countLabel.setText("You have no favorite reports yet.");

            Label emptyLabel = new Label(
                "No favorites yet. Browse Lost Items or Found Items " +
                "and save reports that interest you."
            );

            emptyLabel.setWrapText(true);
            emptyLabel.setMaxWidth(500);
            emptyLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #78877F;" +
                "-fx-padding: 20;"
            );

            favoritesContainer.getChildren().add(emptyLabel);
            return;
        }

        countLabel.setText(
            reports.size() + (reports.size() == 1
                ? " saved report"
                : " saved reports")
        );

        for (ItemReport report : reports) {
            favoritesContainer.getChildren().add(
                createFavoriteCard(report)
            );
        }
    }

    private VBox createFavoriteCard(ItemReport report) {

        VBox card = new VBox(12);
        card.setPrefWidth(310);
        card.setMinWidth(280);
        card.setPadding(new Insets(20));

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 12;"
        );

        String reportType = report instanceof FoundReport
            ? "FOUND ITEM"
            : "LOST ITEM";

        Label typeLabel = new Label(reportType);
        typeLabel.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-color: #EAF1EC;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 5 9;"
        );

        Label title = new Label(
            safeText(report.getTitle())
        );
        title.setWrapText(true);
        title.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label location = new Label(
            "Location: " + safeText(report.getLocation())
        );
        location.setWrapText(true);
        location.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        Label date = new Label(
            "Date: " + (
                report.getItemDate() == null
                    ? "Not specified"
                    : report.getItemDate().toString()
            )
        );
        date.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        Label reference = new Label(
            "Reference: " + safeText(report.getReferenceCode())
        );
        reference.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        Button viewButton = new Button("View Details");
        viewButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        viewButton.setOnAction(event -> {
            String returnTo = report instanceof FoundReport
                ? "Found Items"
                : "Lost Items";

            ItemDetailsScreen detailsScreen =
                new ItemDetailsScreen(stage, report, returnTo);

            stage.getScene().setRoot(detailsScreen.getView());
        });

        Button removeButton = new Button("Remove");
        removeButton.setStyle(
            "-fx-background-color: #FCEEEE;" +
            "-fx-text-fill: #B54747;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        removeButton.setOnAction(event -> removeFavorite(report));

        javafx.scene.layout.HBox actions =
            new javafx.scene.layout.HBox(10, viewButton, removeButton);

        actions.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
            typeLabel,
            title,
            location,
            date,
            reference,
            actions
        );

        return card;
    }

    private void removeFavorite(ItemReport report) {

        User currentUser = AppSession.getCurrentUser();

        Task<Boolean> task = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                return favoriteService.removeFavorite(
                    report.getId(),
                    currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {
            if (Boolean.TRUE.equals(task.getValue())) {
                loadFavorites();
            } else {
                showMessage(
                    "Operation Failed",
                    "This report could not be removed from favorites."
                );
            }
        });

        task.setOnFailed(event -> {
            Throwable error = task.getException();

            if (error != null) {
                error.printStackTrace();
            }

            showMessage(
                "Operation Failed",
                "Could not remove this favorite report."
            );
        });

        Thread thread = new Thread(task, "favorite-removal");
        thread.setDaemon(true);
        thread.start();
    }

    private String safeText(String value) {
        return value == null || value.isBlank()
            ? "Not specified"
            : value;
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Favorites":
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

            case "Report Item":
                ReportItemScreen report = new ReportItemScreen(stage);
                stage.getScene().setRoot(report.getView());
                break;

            case "Claims":
                ClaimsScreen claims = new ClaimsScreen(stage);
                stage.getScene().setRoot(claims.getView());
                break;

            case "Notifications":
                NotificationsScreen notifications =
                    new NotificationsScreen(stage);
                stage.getScene().setRoot(notifications.getView());
                break;

            case "Profile":
                ProfileScreen profile = new ProfileScreen(stage);
                stage.getScene().setRoot(profile.getView());
                break;

            case "Settings":
                SettingsScreen settings = new SettingsScreen(stage);
                stage.getScene().setRoot(settings.getView());
                break;

            case "Claims Review":
                AdminClaimsScreen admin = new AdminClaimsScreen(stage);
                stage.getScene().setRoot(admin.getView());
                break;

            case "Potential Matches":
                PotentialMatchesScreen matches =
                    new PotentialMatchesScreen(stage);
                stage.getScene().setRoot(matches.getView());
                break;

            case "Logout":
                LoginScreen login = new LoginScreen(stage);
                stage.getScene().setRoot(login.getView());
                break;

            case "Saved Searches":
                SavedSearchesScreen savedSearches =
                        new SavedSearchesScreen(stage);

                stage.getScene().setRoot(savedSearches.getView());
                break;

            default:
                showMessage(
                    "Navigation",
                    page + " screen is not available."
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
