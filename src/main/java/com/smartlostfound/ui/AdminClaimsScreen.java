
package com.smartlostfound.ui;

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

import javafx.concurrent.Task;
import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminClaimsScreen {

    private final Stage stage;
    private final ClaimService claimService = new ClaimService();

    private BorderPane root;

    private TableView<Claim> claimsTable;
    private TextField searchField;
    private ComboBox<String> statusFilter;

    private TextArea evidenceArea;
    private TextArea reasonArea;

    private Label itemValue;
    private Label claimantValue;
    private Label emailValue;
    private Label statusValue;
    private Label submittedValue;
    private Label attachmentValue;
    private Label reviewerValue;

    private Label totalValue;
    private Label pendingValue;
    private Label approvedValue;
    private Label rejectedValue;

    private Button startReviewButton;
    private Button approveButton;
    private Button rejectButton;
    private Button returnedButton;

    private Label operationLabel;

    private List<Claim> claims = new ArrayList<>();
    private Claim selectedClaim;

    public AdminClaimsScreen(Stage stage) {

        this.stage = stage;

        if (!AppSession.isAdmin()) {
            throw new SecurityException(
                "Administrator permission is required."
            );
        }

        createUI();
    }

    // =========================================
    // CREATE UI
    // =========================================

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        Sidebar sidebar = new Sidebar(
            "Claims Review",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 35, 30, 35));

        // Header
        Label title = new Label("Claims Review");

        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Review ownership claims and manage item returns."
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Summary cards
        HBox summaryCards = new HBox(
            15,
            createSummaryCard("Total Claims", "0", 0),
            createSummaryCard("Pending Review", "0", 1),
            createSummaryCard("Approved", "0", 2),
            createSummaryCard("Rejected", "0", 3)
        );

        // Search
        searchField = new TextField();
        searchField.setPromptText(
            "Search by item, claimant, or evidence..."
        );
        searchField.setPrefHeight(40);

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
        statusFilter.setPrefHeight(40);

        HBox filters = new HBox(12, searchField, statusFilter);
        filters.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Main review area
        HBox reviewArea = createReviewArea();

        VBox.setVgrow(reviewArea, Priority.ALWAYS);

        content.getChildren().addAll(
            header,
            summaryCards,
            filters,
            reviewArea
        );

        ScrollPane mainScroll = new ScrollPane(content);

        mainScroll.setFitToWidth(true);
        mainScroll.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );
        mainScroll.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        mainScroll.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(mainScroll);

        // Search and filter listeners
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) -> filterClaims()
        );

        statusFilter.valueProperty().addListener(
            (observable, oldValue, newValue) -> filterClaims()
        );

        // Keyboard navigation
        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );

        loadClaims();
    }

    // =========================================
    // SUMMARY CARDS
    // =========================================

    private VBox createSummaryCard(
        String title,
        String value,
        int index
    ) {

        VBox card = new VBox(8);

        card.setPadding(new Insets(16));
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

        switch (index) {
            case 0 -> totalValue = valueLabel;
            case 1 -> pendingValue = valueLabel;
            case 2 -> approvedValue = valueLabel;
            case 3 -> rejectedValue = valueLabel;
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
    // REVIEW AREA
    // =========================================

    private HBox createReviewArea() {

        HBox area = new HBox(18);

        // -------------------------
        // LEFT: CLAIMS TABLE
        // -------------------------

        VBox tableSection = new VBox(12);

        Label tableTitle = new Label("Submitted Claims");

        tableTitle.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        claimsTable = new TableView<>();

        claimsTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        claimsTable.setPlaceholder(
            new Label("No claims available.")
        );

        TableColumn<Claim, String> itemColumn =
            new TableColumn<>("Item");

        itemColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getFoundReport() == null
                    ? "Unknown"
                    : safeText(
                        data.getValue().getFoundReport().getTitle()
                    )
            )
        );

        TableColumn<Claim, String> claimantColumn =
            new TableColumn<>("Claimant");

        claimantColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getClaimant() == null
                    ? "Unknown"
                    : safeText(
                        data.getValue().getClaimant().getFullName()
                    )
            )
        );

        TableColumn<Claim, String> dateColumn =
            new TableColumn<>("Submitted");

        dateColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getSubmittedAt() == null
                    ? "Unknown"
                    : data.getValue().getSubmittedAt().format(
                        DateTimeFormatter.ofPattern("MMM d, yyyy")
                    )
            )
        );

        TableColumn<Claim, String> statusColumn =
            new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                formatStatus(data.getValue().getStatus())
            )
        );

        claimsTable.getColumns().addAll(
            itemColumn,
            claimantColumn,
            dateColumn,
            statusColumn
        );

        claimsTable.setPrefHeight(500);
        claimsTable.setMinWidth(480);

        VBox.setVgrow(claimsTable, Priority.ALWAYS);

        tableSection.getChildren().addAll(
            tableTitle,
            claimsTable
        );

        HBox.setHgrow(tableSection, Priority.ALWAYS);

        // -------------------------
        // RIGHT: CLAIM DETAILS
        // -------------------------

        VBox detailsPanel = new VBox(13);

        detailsPanel.setPrefWidth(350);
        detailsPanel.setMinWidth(320);
        detailsPanel.setPadding(new Insets(20));

        detailsPanel.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 10;"
        );

        Label detailsTitle = new Label("Claim Details");

        detailsTitle.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        itemValue = createDetailLabel();
        claimantValue = createDetailLabel();
        emailValue = createDetailLabel();
        statusValue = createDetailLabel();
        submittedValue = createDetailLabel();
        attachmentValue = createDetailLabel();
        reviewerValue = createDetailLabel();

        detailsPanel.getChildren().addAll(
            detailsTitle,
            createDetailGroup("Item", itemValue),
            createDetailGroup("Claimant", claimantValue),
            createDetailGroup("Email", emailValue),
            createDetailGroup("Status", statusValue),
            createDetailGroup("Submitted", submittedValue),
            createDetailGroup("Reviewer", reviewerValue)
        );

        Label evidenceTitle = new Label("Ownership Evidence");

        evidenceTitle.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;" +
            "-fx-font-size: 12px;"
        );

        evidenceArea = new TextArea();

        evidenceArea.setPromptText(
            "Select a claim to view its evidence..."
        );

        evidenceArea.setEditable(false);
        evidenceArea.setWrapText(true);
        evidenceArea.setPrefRowCount(4);

        evidenceArea.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-control-inner-background: #F9FAF7;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 6;"
        );

        Label attachmentTitle = new Label("Evidence Attachment");

        attachmentTitle.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;" +
            "-fx-font-size: 12px;"
        );

        detailsPanel.getChildren().addAll(
            evidenceTitle,
            evidenceArea,
            attachmentTitle,
            attachmentValue
        );

        // Decision reason
        Label reasonTitle = new Label("Review Reason");

        reasonTitle.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;" +
            "-fx-font-size: 12px;"
        );

        reasonArea = new TextArea();

        reasonArea.setPromptText(
            "Enter a reason when approving or rejecting..."
        );

        reasonArea.setWrapText(true);
        reasonArea.setPrefRowCount(3);

        reasonArea.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 6;"
        );

        detailsPanel.getChildren().addAll(
            reasonTitle,
            reasonArea
        );

        // Action buttons
        startReviewButton = createActionButton(
            "Start Review",
            "#245747"
        );

        approveButton = createActionButton(
            "Approve",
            "#245747"
        );

        rejectButton = createActionButton(
            "Reject",
            "#A34C43"
        );

        returnedButton = createActionButton(
            "Mark Returned",
            "#D6AA57"
        );

        returnedButton.setStyle(
            "-fx-background-color: #D6AA57;" +
            "-fx-text-fill: #183D32;" +
            "-fx-background-radius: 6;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        startReviewButton.setOnAction(e -> startReview());
        approveButton.setOnAction(e -> approveClaim());
        rejectButton.setOnAction(e -> rejectClaim());
        returnedButton.setOnAction(e -> markAsReturned());

        HBox decisionButtons = new HBox(
            8,
            approveButton,
            rejectButton
        );

        decisionButtons.setAlignment(Pos.CENTER);

        HBox.setHgrow(approveButton, Priority.ALWAYS);
        HBox.setHgrow(rejectButton, Priority.ALWAYS);

        operationLabel = new Label("");

        operationLabel.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 10px;"
        );

        detailsPanel.getChildren().addAll(
            startReviewButton,
            decisionButtons,
            returnedButton,
            operationLabel
        );

        // Initial state
        clearDetails();

        claimsTable.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldValue, newValue) -> {

                selectedClaim = newValue;

                if (newValue == null) {
                    clearDetails();
                } else {
                    showClaimDetails(newValue);
                }

                updateActionButtons();
            });

        area.getChildren().addAll(
            tableSection,
            detailsPanel
        );

        return area;
    }

    // =========================================
    // DETAIL COMPONENTS
    // =========================================

    private VBox createDetailGroup(
        String title,
        Label value
    ) {

        Label heading = new Label(title);

        heading.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-text-fill: #78877F;"
        );

        return new VBox(3, heading, value);
    }

    private Label createDetailLabel() {

        Label label = new Label("Not selected");

        label.setWrapText(true);

        label.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #26352E;"
        );

        return label;
    }

    private Button createActionButton(
        String text,
        String color
    ) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(36);

        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        return button;
    }

    // =========================================
    // LOAD CLAIMS
    // =========================================

    private void loadClaims() {

        selectedClaim = null;

        claimsTable.getSelectionModel().clearSelection();

        clearDetails();

        User administrator = AppSession.getCurrentUser();

        if (administrator == null || !AppSession.isAdmin()) {
            showError("Access Denied", "Administrator access is required.");
            return;
        }

        claimsTable.setPlaceholder(
            new Label("Loading claims...")
        );

        Task<List<Claim>> task = new Task<>() {

            @Override
            protected List<Claim> call() throws Exception {

                return claimService.findAllClaims(administrator);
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

            claimsTable.getItems().clear();

            claimsTable.setPlaceholder(
                new Label("Could not load claims.")
            );

            task.getException().printStackTrace();

            showError(
                "Loading Error",
                "Could not retrieve claims from the database."
            );
        });

        Thread thread = new Thread(task, "admin-claims-loader");
        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // SUMMARY UPDATE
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
                    // Included in total.
                }
            }
        }

        totalValue.setText(String.valueOf(total));
        pendingValue.setText(String.valueOf(pending));
        approvedValue.setText(String.valueOf(approved));
        rejectedValue.setText(String.valueOf(rejected));
    }

    // =========================================
    // SEARCH AND FILTER
    // =========================================

    private void filterClaims() {

        if (claimsTable == null) {
            return;
        }

        String search = searchField.getText() == null
            ? ""
            : searchField.getText().trim().toLowerCase(Locale.ROOT);

        String selectedStatus = statusFilter.getValue();

        List<Claim> filtered = new ArrayList<>();

        for (Claim claim : claims) {

            String item = claim.getFoundReport() == null
                ? ""
                : safeText(claim.getFoundReport().getTitle());

            String claimant = claim.getClaimant() == null
                ? ""
                : safeText(claim.getClaimant().getFullName());

            String evidence = safeText(
                claim.getEvidenceDescription()
            );

            String status = formatStatus(claim.getStatus());

            boolean matchesSearch =
                item.toLowerCase(Locale.ROOT).contains(search)
                || claimant.toLowerCase(Locale.ROOT).contains(search)
                || evidence.toLowerCase(Locale.ROOT).contains(search);

            boolean matchesStatus =
                "All Statuses".equals(selectedStatus)
                || status.equals(selectedStatus);

            if (matchesSearch && matchesStatus) {
                filtered.add(claim);
            }
        }

        claimsTable.setItems(
            FXCollections.observableArrayList(filtered)
        );
    }

    // =========================================
    // DISPLAY CLAIM DETAILS
    // =========================================

    private void showClaimDetails(Claim claim) {

        if (claim == null) {
            clearDetails();
            return;
        }

        itemValue.setText(
            claim.getFoundReport() == null
                ? "Unknown"
                : safeText(claim.getFoundReport().getTitle())
        );

        claimantValue.setText(
            claim.getClaimant() == null
                ? "Unknown"
                : safeText(claim.getClaimant().getFullName())
        );

        emailValue.setText(
            claim.getClaimant() == null
                ? "Not available"
                : safeText(claim.getClaimant().getEmail())
        );

        statusValue.setText(formatStatus(claim.getStatus()));

        submittedValue.setText(
            claim.getSubmittedAt() == null
                ? "Unknown"
                : claim.getSubmittedAt().format(
                    DateTimeFormatter.ofPattern(
                        "MMMM d, yyyy 'at' hh:mm a"
                    )
                )
        );

        reviewerValue.setText(
            claim.getReviewer() == null
                ? "Not assigned"
                : safeText(claim.getReviewer().getFullName())
        );

        evidenceArea.setText(
            safeText(claim.getEvidenceDescription())
        );

        attachmentValue.setText(
            claim.getEvidenceFilePath() == null
                || claim.getEvidenceFilePath().isBlank()
                    ? "No attachment submitted"
                    : claim.getEvidenceFilePath()
        );

        reasonArea.clear();

        updateActionButtons();
    }

    private void clearDetails() {

        selectedClaim = null;

        itemValue.setText("Not selected");
        claimantValue.setText("Not selected");
        emailValue.setText("Not selected");
        statusValue.setText("Not selected");
        submittedValue.setText("Not selected");
        reviewerValue.setText("Not selected");
        attachmentValue.setText("Not selected");

        evidenceArea.clear();
        reasonArea.clear();

        updateActionButtons();
    }

    // =========================================
    // UPDATE BUTTON STATES
    // =========================================

    private void updateActionButtons() {

        boolean hasSelection = selectedClaim != null;

        ClaimStatus status = hasSelection
            ? selectedClaim.getStatus()
            : null;

        startReviewButton.setDisable(
            !hasSelection || status != ClaimStatus.PENDING
        );

        approveButton.setDisable(
            !hasSelection || status != ClaimStatus.UNDER_REVIEW
        );

        rejectButton.setDisable(
            !hasSelection || status != ClaimStatus.UNDER_REVIEW
        );

        returnedButton.setDisable(
            !hasSelection || status != ClaimStatus.APPROVED
        );
    }

    // =========================================
    // START REVIEW
    // =========================================

    private void startReview() {

        if (selectedClaim == null) {
            return;
        }

        performAction(
            "Starting claim review...",
            (claim, admin) ->
                claimService.startReview(claim.getId(), admin)
        );
    }

    // =========================================
    // APPROVE CLAIM
    // =========================================

    private void approveClaim() {

        if (selectedClaim == null) {
            return;
        }

        String reason = reasonArea.getText().trim();

        if (reason.isBlank()) {
            showError(
                "Missing Reason",
                "Please provide a reason before approving this claim."
            );
            return;
        }

        performAction(
            "Approving claim...",
            (claim, admin) ->
                claimService.reviewClaim(
                    claim.getId(),
                    ClaimStatus.APPROVED,
                    reason,
                    admin
                )
        );
    }

    // =========================================
    // REJECT CLAIM
    // =========================================

    private void rejectClaim() {

        if (selectedClaim == null) {
            return;
        }

        String reason = reasonArea.getText().trim();

        if (reason.isBlank()) {
            showError(
                "Missing Reason",
                "Please provide a reason before rejecting this claim."
            );
            return;
        }

        performAction(
            "Rejecting claim...",
            (claim, admin) ->
                claimService.reviewClaim(
                    claim.getId(),
                    ClaimStatus.REJECTED,
                    reason,
                    admin
                )
        );
    }

    // =========================================
    // MARK AS RETURNED
    // =========================================

    private void markAsReturned() {

        if (selectedClaim == null) {
            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Return");
        confirmation.setHeaderText("Mark item as returned?");
        confirmation.setContentText(
            "Confirm that this item has been returned to its owner."
        );

        if (confirmation.showAndWait().isEmpty()
                || confirmation.getResult().getButtonData()
                    != javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {
            return;
        }

        performAction(
            "Updating return status...",
            (claim, admin) ->
                claimService.markAsReturned(
                    claim.getId(),
                    admin
                )
        );
    }

    // =========================================
    // RUN DATABASE ACTION IN BACKGROUND
    // =========================================

    private void performAction(
        String message,
        ClaimAction action
    ) {

        if (selectedClaim == null) {
            return;
        }

        User administrator = AppSession.getCurrentUser();
        Claim claim = selectedClaim;

        startReviewButton.setDisable(true);
        approveButton.setDisable(true);
        rejectButton.setDisable(true);
        returnedButton.setDisable(true);

        operationLabel.setText(message);

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() throws Exception {

                return action.execute(claim, administrator);
            }
        };

        task.setOnSucceeded(event -> {

            if (Boolean.TRUE.equals(task.getValue())) {

                operationLabel.setText("Operation completed.");

                showMessage(
                    "Success",
                    "The claim has been updated successfully."
                );

                loadClaims();

            } else {

                operationLabel.setText("No changes were made.");

                updateActionButtons();
            }
        });

        task.setOnFailed(event -> {

            Throwable error = task.getException();

            operationLabel.setText("Operation failed.");

            updateActionButtons();

            showError(
                "Operation Failed",
                error == null || error.getMessage() == null
                    ? "Could not update the claim."
                    : error.getMessage()
            );

            if (error != null) {
                error.printStackTrace();
            }
        });

        Thread thread = new Thread(task, "claim-review-action");
        thread.setDaemon(true);
        thread.start();
    }

    @FunctionalInterface
    private interface ClaimAction {

        boolean execute(
            Claim claim,
            User administrator
        ) throws Exception;
    }

    // =========================================
    // NAVIGATION
    // =========================================

    private void handleNavigation(String page) {

        switch (page) {

            case "Claims Review":
                return;

            case "Claims":
                ClaimsScreen claimsScreen = new ClaimsScreen(stage);
                stage.getScene().setRoot(claimsScreen.getView());
                break;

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

            case "Logout":
                LoginScreen login = new LoginScreen(stage);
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
                FavoritesScreen favorites = new FavoritesScreen(stage);
                stage.getScene().setRoot(favorites.getView());
                break;

            default:
                showMessage(
                    "Navigation",
                    "This screen is not available yet."
                );
        }
    }

    // =========================================
    // HELPERS
    // =========================================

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

    private String safeText(String value) {

        return value == null || value.isBlank()
            ? "Not specified"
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
