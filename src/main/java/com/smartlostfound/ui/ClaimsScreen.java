
package com.smartlostfound.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.Claim;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ClaimStatus;
import com.smartlostfound.service.ClaimService;
import com.smartlostfound.util.KeyboardNavigation;
import com.smartlostfound.util.LanguageManager;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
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
import com.smartlostfound.util.AppDialog;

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
        root.getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm()
        );
        root.setStyle("-fx-background-color: #F5F3EC;");

        root.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

        Sidebar sidebar = new Sidebar(
            "Claims",
            page -> handleNavigation(page)
        );

        // BorderPane mirrors its left/right slots under RTL orientation.
        // Use the logical left slot so the sidebar appears on the visual right.
        root.setLeft(sidebar);

        VBox content = new VBox(25);
        content.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label(
            LanguageManager.get("claims.title")
        );

        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            LanguageManager.get("claims.subtitle")
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Summary cards
        HBox summaryCards = new HBox(
            15,
            createSummaryCard(
                LanguageManager.get("claims.total"),
                "#EAF1EC",
                0
            ),
            createSummaryCard(
                LanguageManager.get("claims.pending"),
                "#FFF4DF",
                1
            ),
            createSummaryCard(
                LanguageManager.get("claims.approved"),
                "#EAF1EC",
                2
            ),
            createSummaryCard(
                LanguageManager.get("claims.rejected"),
                "#FCEBE8",
                3
            )
        );

        // Search
        searchField = new TextField();

        searchField.setPromptText(
            LanguageManager.get("claims.searchPrompt")
        );

        searchField.getStyleClass().add("search-field");

        searchField.setPrefHeight(42);
        searchField.setPrefWidth(350);
        searchField.setMinWidth(220);

        // Status filter
        statusFilter = new ComboBox<>();

        statusFilter.getItems().addAll(
            LanguageManager.get("claims.allStatuses"),
            LanguageManager.get("claims.pending"),
            LanguageManager.get("claims.underReview"),
            LanguageManager.get("claims.approved"),
            LanguageManager.get("claims.rejected"),
            LanguageManager.get("claims.returned")
        );

        statusFilter.setValue(
            LanguageManager.get("claims.allStatuses")
        );

        statusFilter.getStyleClass().add("filter-combo");

        statusFilter.setPrefHeight(42);
        statusFilter.setPrefWidth(210);
        statusFilter.setMinWidth(180);

        FlowPane filters = new FlowPane(
            12,
            12,
            searchField,
            statusFilter
        );

        filters.getStyleClass().add("filter-bar");

        filters.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );
        filters.setAlignment(
            LanguageManager.isArabic()
                ? Pos.CENTER_RIGHT
                : Pos.CENTER_LEFT
        );

        // Claims section
        Label claimsTitle = new Label(
            LanguageManager.get("claims.yourClaims")
        );

        claimsTitle.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        claimsContainer = new FlowPane();
        claimsContainer.setHgap(18);
        claimsContainer.setVgap(18);
        claimsContainer.setPrefWrapLength(850);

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

        scrollPane.getStyleClass().add("app-scroll-pane");

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        // Listeners
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) -> filterClaims()
        );

        statusFilter.valueProperty().addListener(
            (observable, oldValue, newValue) -> filterClaims()
        );

        // Load actual claims from the database
        loadClaims();

        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );
    }

    private VBox createSummaryCard(
        String title,
        String backgroundColor,
        int index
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

        Label valueLabel = new Label("0");

        valueLabel.setStyle(
            "-fx-font-size: 23px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        switch (index) {
            case 0 -> totalClaimsValue = valueLabel;
            case 1 -> pendingClaimsValue = valueLabel;
            case 2 -> approvedClaimsValue = valueLabel;
            case 3 -> rejectedClaimsValue = valueLabel;
        }

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        card.getChildren().addAll(valueLabel, titleLabel);

        return card;
    }

    // =========================================
    // LOAD CLAIMS FROM DATABASE
    // =========================================

    private void loadClaims() {

        claimsContainer.getChildren().clear();

        Label loadingLabel = new Label(
            LanguageManager.get("claims.loading")
        );

        loadingLabel.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 20px;"
        );

        claimsContainer.getChildren().add(loadingLabel);

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {

            showMessage(
                LanguageManager.get("claims.sessionError"),
                LanguageManager.get("claims.loginAgain")
            );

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

            List<Claim> result = task.getValue();

            claims = result == null
                ? new ArrayList<>()
                : result;

            updateSummaryCards();
            filterClaims();
        });

        task.setOnFailed(event -> {

            claims.clear();

            updateSummaryCards();

            claimsContainer.getChildren().clear();

            Label errorLabel = new Label(
                LanguageManager.get("claims.loadError")
            );

            errorLabel.setStyle(
                "-fx-text-fill: #B45B50;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
            );

            claimsContainer.getChildren().add(errorLabel);

            if (task.getException() != null) {
                task.getException().printStackTrace();
            }
        });

        Thread thread = new Thread(task, "claims-loader");
        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // UPDATE SUMMARY CARDS
    // =========================================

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

    // =========================================
    // FILTER CLAIMS
    // =========================================

    private void filterClaims() {

        claimsContainer.getChildren().clear();

        String searchText = searchField.getText()
            .trim()
            .toLowerCase();

        ClaimStatus selectedStatus = getSelectedStatus();

        int resultCount = 0;

        for (Claim claim : claims) {

            String itemName = getItemName(claim);

            boolean matchesSearch =
                itemName.toLowerCase().contains(searchText);

            boolean matchesStatus =
                selectedStatus == null ||
                claim.getStatus() == selectedStatus;

            if (matchesSearch && matchesStatus) {

                claimsContainer.getChildren().add(
                    createClaimCard(claim)
                );

                resultCount++;
            }
        }

        if (resultCount == 0) {

            Label emptyMessage = new Label(
                LanguageManager.get("claims.noResults")
            );

            emptyMessage.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
            );

            claimsContainer.getChildren().add(emptyMessage);
        }
    }

    private ClaimStatus getSelectedStatus() {

        String selected = statusFilter.getValue();

        if (selected == null ||
            selected.equals(LanguageManager.get("claims.allStatuses"))) {
            return null;
        }

        if (selected.equals(LanguageManager.get("claims.pending"))) {
            return ClaimStatus.PENDING;
        }

        if (selected.equals(LanguageManager.get("claims.underReview"))) {
            return ClaimStatus.UNDER_REVIEW;
        }

        if (selected.equals(LanguageManager.get("claims.approved"))) {
            return ClaimStatus.APPROVED;
        }

        if (selected.equals(LanguageManager.get("claims.rejected"))) {
            return ClaimStatus.REJECTED;
        }

        if (selected.equals(LanguageManager.get("claims.returned"))) {
            return ClaimStatus.RETURNED;
        }

        return null;
    }

    // =========================================
    // CREATE CLAIM CARD
    // =========================================

    
    private VBox createClaimCard(Claim claim) {

        VBox card = new VBox(13);
        card.setPrefWidth(420);
        card.setMinWidth(420);
        card.setMinHeight(190);
        card.setPadding(new Insets(18));
        card.setMaxWidth(420);

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 10;"
        );

        Label itemName = new Label(getItemName(claim));

        itemName.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label submittedDate = new Label(
            LanguageManager.get("claims.submitted") + " " +
            formatDate(claim.getSubmittedAt())
        );

        submittedDate.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        Label location = new Label(
            LanguageManager.get("claims.itemLocation") + " " +
            getItemLocation(claim)
        );

        location.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #64776C;"
        );

        Label status = new Label(
            getTranslatedClaimStatus(claim.getStatus())
        );

        status.setStyle(getStatusStyle(claim.getStatus()));

        Button detailsButton = new Button(
            LanguageManager.get("claims.viewDetails")
        );

        detailsButton.setPrefHeight(34);

        detailsButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        detailsButton.setOnAction(
            event -> showClaimDetails(claim)
        );

        HBox bottom = new HBox(10);
        bottom.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(status, Priority.ALWAYS);

        bottom.getChildren().add(status);

        // Messaging is available only for approved claims.
        if (claim.getStatus() == ClaimStatus.APPROVED) {

            Button messageButton = new Button("Message");

            messageButton.setPrefHeight(34);

            messageButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
            );

            messageButton.setOnAction(event -> {

                MessagingScreen messagingScreen =
                    new MessagingScreen(stage, claim.getId());

                stage.getScene().setRoot(
                    messagingScreen.getView()
                );
            });

            bottom.getChildren().add(messageButton);
        }

        bottom.getChildren().add(detailsButton);

        card.getChildren().addAll(
            itemName,
            submittedDate,
            location,
            bottom
        );

        return card;
    }


    // =========================================
    // STATUS STYLE
    // =========================================

    private String getStatusStyle(ClaimStatus status) {

        String background;
        String textColor;

        if (status == null) {

            background = "#F5F3EC";
            textColor = "#64776C";

        } else {

            switch (status) {

                case APPROVED:
                case RETURNED:
                    background = "#EAF1EC";
                    textColor = "#245747";
                    break;

                case REJECTED:
                    background = "#FCEBE8";
                    textColor = "#A34C43";
                    break;

                case UNDER_REVIEW:
                    background = "#FFF4DF";
                    textColor = "#9B7130";
                    break;

                default:
                    background = "#F5F3EC";
                    textColor = "#64776C";
            }
        }

        return
            "-fx-background-color: " + background + ";" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 5 9;" +
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;";
    }

    // =========================================
    // CLAIM DETAILS
    // =========================================

    private void showClaimDetails(Claim claim) {

        showMessage(
            LanguageManager.get("claims.detailsTitle"),

            LanguageManager.get("claims.item") + " " +
            getItemName(claim) +

            "\n" +
            LanguageManager.get("claims.submitted") + " " +
            formatDate(claim.getSubmittedAt()) +

            "\n" +
            LanguageManager.get("claims.location") + " " +
            getItemLocation(claim) +

            "\n" +
            LanguageManager.get("claims.status") + " " +
            getTranslatedClaimStatus(claim.getStatus()) +

            "\n\n" +
            LanguageManager.get("claims.evidence") + " " +
            safeText(
                claim.getEvidenceDescription()
            ) +

            "\n\n" +
            LanguageManager.get("claims.detailsUnavailable")
        );
    }

    // =========================================
    // HELPER METHODS
    // =========================================

    private String getItemName(Claim claim) {

        if (claim == null || claim.getFoundReport() == null) {
            return LanguageManager.get("claims.unknownItem");
        }

        return safeText(
            claim.getFoundReport().getTitle()
        );
    }

    private String getItemLocation(Claim claim) {

        if (claim == null || claim.getFoundReport() == null) {
            return LanguageManager.get("claims.notSpecified");
        }

        return safeText(
            claim.getFoundReport().getLocation()
        );
    }

    private String safeText(String value) {

        return value == null || value.isBlank()
            ? LanguageManager.get("claims.notSpecified")
            : value;
    }

    private String formatDate(LocalDateTime date) {

        if (date == null) {
            return LanguageManager.get("claims.unknownDate");
        }

        Locale locale = LanguageManager.isArabic()
            ? Locale.forLanguageTag("ar")
            : Locale.ENGLISH;

        DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("MMM d, yyyy", locale);

        return date.format(formatter);
    }

    private String getTranslatedClaimStatus(ClaimStatus status) {

        if (status == null) {
            return LanguageManager.get("claims.unknownStatus");
        }

        return switch (status) {

            case PENDING ->
                LanguageManager.get("claims.pending");

            case UNDER_REVIEW ->
                LanguageManager.get("claims.underReview");

            case APPROVED ->
                LanguageManager.get("claims.approved");

            case REJECTED ->
                LanguageManager.get("claims.rejected");

            case RETURNED ->
                LanguageManager.get("claims.returned");
        };
    }

    // =========================================
    // NAVIGATION
    // =========================================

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
                ReportItemScreen reportScreen =
                    new ReportItemScreen(stage);

                stage.getScene().setRoot(reportScreen.getView());
                break;

            case "Logout":
                LoginScreen loginScreen = new LoginScreen(stage);
                stage.getScene().setRoot(loginScreen.getView());
                break;

            case "Notifications":
                NotificationsScreen notificationsScreen =
                    new NotificationsScreen(stage);

                stage.getScene().setRoot(
                    notificationsScreen.getView()
                );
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
                AdminClaimsScreen adminClaims =
                    new AdminClaimsScreen(stage);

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
                FavoritesScreen favorites =
                    new FavoritesScreen(stage);

                stage.getScene().setRoot(favorites.getView());
                break;

            default:
                showMessage(
                    LanguageManager.get("claims.navigation"),
                    page + " " +
                    LanguageManager.get("claims.comingSoon")
                );
        }
    }

    // =========================================
    // MESSAGE
    // =========================================

    private void showMessage(String title, String message) {
        AppDialog.showInfo(title, message);
    }

    public BorderPane getView() {
        return root;
    }
}
