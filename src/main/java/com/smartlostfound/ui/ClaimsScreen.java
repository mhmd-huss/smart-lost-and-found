
package com.smartlostfound.ui;

import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.Claim;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ClaimStatus;
import com.smartlostfound.service.ClaimService;

import javafx.concurrent.Task;

public class ClaimsScreen {

    private Stage stage;
    private BorderPane root;

    private TextField searchField;
    private ComboBox<String> statusFilter;
    private FlowPane claimsContainer;

    private final ClaimService claimService = new ClaimService();

    private List<Claim> claims = new ArrayList<>();

    private Label totalClaimsValue;
    private Label pendingClaimsValue;
    private Label approvedClaimsValue;
    private Label rejectedClaimsValue;

    public ClaimsScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Claims",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label("Claims Management");
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Track your submitted claims and their review progress."
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Summary cards
        HBox summaryCards = new HBox(15,
            createSummaryCard("Total Claims", "0", "#EAF1EC"),
            createSummaryCard("Pending", "0", "#FFF4DF"),
            createSummaryCard("Approved", "0", "#EAF1EC"),
            createSummaryCard("Rejected", "0", "#FCEBE8")
        );

        // Search
        searchField = new TextField();
        searchField.setPromptText("Search by item name...");
        searchField.setPrefHeight(42);
        searchField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 7;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 7;" +
            "-fx-padding: 0 12px;" +
            "-fx-font-size: 12px;"
        );

        // Status filter
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll(
            "All Statuses",
            "Pending",
            "Under Review",
            "Approved",
            "Rejected",
            "Returned"
        );

        statusFilter.setValue("All Statuses");
        statusFilter.setPrefHeight(42);

        HBox filters = new HBox(12, searchField, statusFilter);
        filters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Claims section
        Label claimsTitle = new Label("Your Claims");
        claimsTitle.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        claimsContainer = new FlowPane();
        claimsContainer.setHgap(18);
        claimsContainer.setVgap(18);
        claimsContainer.setPrefWrapLength(850);

        loadClaims();

        // Listeners
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) -> filterClaims()
        );

        statusFilter.valueProperty().addListener(
            (observable, oldValue, newValue) -> filterClaims()
        );

        VBox mainContent = new VBox(
            22,
            header,
            summaryCards,
            filters,
            claimsTitle,
            claimsContainer
        );

        content.getChildren().add(mainContent);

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
    }

    private VBox createSummaryCard(
        String title,
        String value,
        String backgroundColor
    ) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(17));
        card.setPrefWidth(180);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 9;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 9;"
        );

        Label valueLabel = new Label(value);
        valueLabel.setStyle(
            "-fx-font-size: 23px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        switch (title) {
            case "Total Claims" -> totalClaimsValue = valueLabel;
            case "Pending" -> pendingClaimsValue = valueLabel;
            case "Approved" -> approvedClaimsValue = valueLabel;
            case "Rejected" -> rejectedClaimsValue = valueLabel;
        }

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        card.getChildren().addAll(valueLabel, titleLabel);

        return card;
    }

    private void loadClaims() {

        claimsContainer.getChildren().clear();

        Label loadingLabel = new Label("Loading your claims...");

        loadingLabel.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 20px;"
        );

        claimsContainer.getChildren().add(loadingLabel);

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        Task<List<Claim>> task = new Task<>() {

            @Override
            protected List<Claim> call() throws Exception {

                return claimService.findByClaimant(
                    currentUser.getId(),
                    currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            claims = task.getValue();

            updateSummaryCards();
            filterClaims();
        });

        task.setOnFailed(event -> {

            claims.clear();
            updateSummaryCards();

            claimsContainer.getChildren().clear();

            Label errorLabel = new Label(
                "Could not load your claims from the database."
            );

            errorLabel.setStyle(
                "-fx-text-fill: #B45B50;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
            );

            claimsContainer.getChildren().add(errorLabel);

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task, "claims-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private void updateSummaryCards() {

        int total = claims.size();
        int pending = 0;
        int approved = 0;
        int rejected = 0;

        for (Claim claim : claims) {

            if (claim.getStatus() == null) {
                continue;
            }

            switch (claim.getStatus()) {

                case PENDING, UNDER_REVIEW -> pending++;

                case APPROVED -> approved++;

                case REJECTED -> rejected++;

                case RETURNED -> {
                    // Returned claims are included in total.
                }
            }
        }

        totalClaimsValue.setText(String.valueOf(total));
        pendingClaimsValue.setText(String.valueOf(pending));
        approvedClaimsValue.setText(String.valueOf(approved));
        rejectedClaimsValue.setText(String.valueOf(rejected));
    }

    private void filterClaims() {

        claimsContainer.getChildren().clear();

        String searchText = searchField.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

        String selectedStatus = statusFilter.getValue();

        int resultCount = 0;

        for (Claim claim : claims) {

            String itemName = claim.getFoundReport() == null
                ? ""
                : safeText(claim.getFoundReport().getTitle());

            String location = claim.getFoundReport() == null
                ? ""
                : safeText(claim.getFoundReport().getLocation());

            String evidence = safeText(claim.getEvidenceDescription());

            String status = formatStatus(claim.getStatus());

            boolean matchesSearch =
                itemName.toLowerCase(Locale.ROOT).contains(searchText)
                || location.toLowerCase(Locale.ROOT).contains(searchText)
                || evidence.toLowerCase(Locale.ROOT).contains(searchText);

            boolean matchesStatus =
                "All Statuses".equals(selectedStatus)
                || status.equals(selectedStatus);

            if (matchesSearch && matchesStatus) {

                claimsContainer.getChildren().add(
                    createClaimCard(claim)
                );

                resultCount++;
            }
        }

        if (resultCount == 0) {

            Label emptyMessage = new Label(
                claims.isEmpty()
                    ? "You haven't submitted any claims yet."
                    : "No claims match your search."
            );

            emptyMessage.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
            );

            claimsContainer.getChildren().add(emptyMessage);
        }
    }

    private VBox createClaimCard(Claim claim) {

        VBox card = new VBox(13);

        card.setPrefWidth(350);
        card.setMinHeight(190);
        card.setPadding(new Insets(18));

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 10;"
        );

        String itemName = claim.getFoundReport() == null
            ? "Unknown Item"
            : safeText(claim.getFoundReport().getTitle());

        String location = claim.getFoundReport() == null
            ? "Not specified"
            : safeText(claim.getFoundReport().getLocation());

        String submittedDate = claim.getSubmittedAt() == null
            ? "Unknown date"
            : claim.getSubmittedAt().format(
                DateTimeFormatter.ofPattern("MMMM d, yyyy")
            );

        String statusText = formatStatus(claim.getStatus());

        Label itemNameLabel = new Label(itemName);

        itemNameLabel.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label dateLabel = new Label(
            "Submitted: " + submittedDate
        );

        dateLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        Label locationLabel = new Label(
            "Item Location: " + location
        );

        locationLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #64776C;"
        );

        Label status = new Label(statusText);
        status.setStyle(getStatusStyle(statusText));

        Button detailsButton = new Button("View Details");

        detailsButton.setPrefHeight(34);

        detailsButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        detailsButton.setOnAction(e -> showClaimDetails(claim));

        Button messageButton = new Button("Message");

        messageButton.setPrefHeight(34);

        messageButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        messageButton.setVisible(
            claim.getStatus() == ClaimStatus.APPROVED
        );

        messageButton.setManaged(
            claim.getStatus() == ClaimStatus.APPROVED
        );

        messageButton.setOnAction(e -> {

            MessagingScreen messagingScreen =
                    new MessagingScreen(stage, claim.getId());

            stage.getScene().setRoot(messagingScreen.getView());
        });

        HBox bottom = new HBox(
            10,
            status,
            messageButton,
            detailsButton
        );
        bottom.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(status, Priority.ALWAYS);

        card.getChildren().addAll(
            itemNameLabel,
            dateLabel,
            locationLabel,
            bottom
        );

        return card;
    }

    private String getStatusStyle(String status) {

        String background;
        String textColor;

        switch (status) {

            case "Approved":
            case "Returned":
                background = "#EAF1EC";
                textColor = "#245747";
                break;

            case "Rejected":
                background = "#FCEBE8";
                textColor = "#A34C43";
                break;

            case "Under Review":
                background = "#FFF4DF";
                textColor = "#9B7130";
                break;

            default:
                background = "#F5F3EC";
                textColor = "#64776C";
        }

        return
            "-fx-background-color: " + background + ";" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 5 9;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;";
    }

    private void showClaimDetails(Claim claim) {

        String itemName = claim.getFoundReport() == null
            ? "Unknown"
            : safeText(claim.getFoundReport().getTitle());

        String location = claim.getFoundReport() == null
            ? "Not specified"
            : safeText(claim.getFoundReport().getLocation());

        String submittedDate = claim.getSubmittedAt() == null
            ? "Unknown"
            : claim.getSubmittedAt().toString();

        String reviewedDate = claim.getReviewedAt() == null
            ? "Not reviewed yet"
            : claim.getReviewedAt().toString();

        String reviewer = claim.getReviewer() == null
            ? "Not assigned"
            : safeText(claim.getReviewer().getFullName());

        String reason = claim.getReviewReason() == null
            ? "No review reason provided."
            : claim.getReviewReason();

        String details =
            "Item: " + itemName +
            "\nLocation: " + location +
            "\nStatus: " + formatStatus(claim.getStatus()) +
            "\nSubmitted: " + submittedDate +
            "\n\nEvidence Description:\n" +
            safeText(claim.getEvidenceDescription()) +
            "\n\nReviewer: " + reviewer +
            "\nReviewed: " + reviewedDate +
            "\nReview Reason: " + reason;

        showMessage("Claim Details", details);
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Claims":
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

            case "Logout":
                LoginScreen loginScreen = new LoginScreen(stage);
                stage.getScene().setRoot(loginScreen.getView());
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

    private String safeText(String value) {
        return value == null || value.isBlank()
            ? "Not specified"
            : value;
    }

    private String formatStatus(ClaimStatus status) {

        if (status == null) {
            return "Unknown";
        }

        return switch (status) {
            case PENDING -> "Pending";
            case UNDER_REVIEW -> "Under Review";
            case APPROVED -> "Approved";
            case REJECTED -> "Rejected";
            case RETURNED -> "Returned";
        };
    }
}
