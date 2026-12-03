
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
import com.smartlostfound.util.LanguageManager;

import javafx.concurrent.Task;
import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.NodeOrientation;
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
import com.smartlostfound.util.AppDialog;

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
                LanguageManager.get("adminClaims.permissionRequired")
            );
        }

        createUI();
    }

    // =========================================
    // CREATE UI
    // =========================================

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
            "Claims Review",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(22);
        content.setPadding(new Insets(30, 35, 30, 35));

        // Header
        Label title = new Label(LanguageManager.get("adminClaims.title"));

        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            LanguageManager.get("adminClaims.subtitle")
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Summary cards
        HBox summaryCards = new HBox(
            15,
            createSummaryCard(LanguageManager.get("adminClaims.totalClaims"), "0", 0),
            createSummaryCard(LanguageManager.get("adminClaims.pendingReview"), "0", 1),
            createSummaryCard(LanguageManager.get("adminClaims.approved"), "0", 2),
            createSummaryCard(LanguageManager.get("adminClaims.rejected"), "0", 3)
        );

        // Search
        searchField = new TextField();
        searchField.setPromptText(
            LanguageManager.get("adminClaims.searchPrompt")
        );
        searchField.setPrefWidth(350);
        searchField.setMinWidth(220);
        searchField.setPrefHeight(42);
        searchField.getStyleClass().add("search-field");

        // Status filter
        statusFilter = new ComboBox<>();

        statusFilter.getItems().addAll(
            LanguageManager.get("adminClaims.allStatuses"),
            LanguageManager.get("adminClaims.pending"),
            LanguageManager.get("adminClaims.underReview"),
            LanguageManager.get("adminClaims.approved"),
            LanguageManager.get("adminClaims.rejected"),
            LanguageManager.get("adminClaims.returned")
        );

        statusFilter.setValue(LanguageManager.get("adminClaims.allStatuses"));
        statusFilter.setPrefWidth(210);
        statusFilter.setMinWidth(180);
        statusFilter.setPrefHeight(42);
        statusFilter.getStyleClass().add("filter-combo");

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
        mainScroll.getStyleClass().add("app-scroll-pane");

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

        Label tableTitle = new Label(LanguageManager.get("adminClaims.submittedClaims"));

        tableTitle.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        claimsTable = new TableView<>();
        claimsTable.getStyleClass().add("claims-table");
        claimsTable.setFixedCellSize(42);

        claimsTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        claimsTable.setPlaceholder(
            new Label(LanguageManager.get("adminClaims.noClaims"))
        );

        TableColumn<Claim, String> itemColumn =
            new TableColumn<>(LanguageManager.get("adminClaims.item"));

        itemColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getFoundReport() == null
                    ? LanguageManager.get("adminClaims.unknown")
                    : safeText(
                        data.getValue().getFoundReport().getTitle()
                    )
            )
        );

        TableColumn<Claim, String> claimantColumn =
            new TableColumn<>(LanguageManager.get("adminClaims.claimant"));

        claimantColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getClaimant() == null
                    ? LanguageManager.get("adminClaims.unknown")
                    : safeText(
                        data.getValue().getClaimant().getFullName()
                    )
            )
        );

        TableColumn<Claim, String> dateColumn =
            new TableColumn<>(LanguageManager.get("adminClaims.submitted"));

        dateColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getSubmittedAt() == null
                    ? LanguageManager.get("adminClaims.unknown")
                    : data.getValue().getSubmittedAt().format(
                        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.forLanguageTag(LanguageManager.getCurrentLanguage()))
                    )
            )
        );

        TableColumn<Claim, String> statusColumn =
            new TableColumn<>(LanguageManager.get("adminClaims.status"));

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

        claimsTable.setPrefHeight(420);
        claimsTable.setMinHeight(390);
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

        Label detailsTitle = new Label(LanguageManager.get("adminClaims.claimDetails"));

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
            createDetailGroup(LanguageManager.get("adminClaims.item"), itemValue),
            createDetailGroup(LanguageManager.get("adminClaims.claimant"), claimantValue),
            createDetailGroup(LanguageManager.get("adminClaims.email"), emailValue),
            createDetailGroup(LanguageManager.get("adminClaims.status"), statusValue),
            createDetailGroup(LanguageManager.get("adminClaims.submitted"), submittedValue),
            createDetailGroup(LanguageManager.get("adminClaims.reviewer"), reviewerValue)
        );

        Label evidenceTitle = new Label(LanguageManager.get("adminClaims.ownershipEvidence"));

        evidenceTitle.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;" +
            "-fx-font-size: 12px;"
        );

        evidenceArea = new TextArea();
        evidenceArea.getStyleClass().add("claim-details-text-area");

        evidenceArea.setPromptText(
            LanguageManager.get("adminClaims.evidencePrompt")
        );

        evidenceArea.setEditable(false);
        evidenceArea.setWrapText(true);
        evidenceArea.setPrefRowCount(4);

        Label attachmentTitle = new Label(LanguageManager.get("adminClaims.evidenceAttachment"));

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
        Label reasonTitle = new Label(LanguageManager.get("adminClaims.reviewReason"));

        reasonTitle.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;" +
            "-fx-font-size: 12px;"
        );

        reasonArea = new TextArea();
        reasonArea.getStyleClass().add("claim-details-text-area");

        reasonArea.setPromptText(
            LanguageManager.get("adminClaims.reasonPrompt")
        );

        reasonArea.setWrapText(true);
        reasonArea.setPrefRowCount(3);

        detailsPanel.getChildren().addAll(
            reasonTitle,
            reasonArea
        );

        // Action buttons
        startReviewButton = createActionButton(
            LanguageManager.get("adminClaims.startReview"),
            "#245747"
        );

        approveButton = createActionButton(
            LanguageManager.get("adminClaims.approve"),
            "#245747"
        );

        rejectButton = createActionButton(
            LanguageManager.get("adminClaims.reject"),
            "#A34C43"
        );

        returnedButton = createActionButton(
            LanguageManager.get("adminClaims.markReturned"),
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

        ScrollPane detailsScroll = new ScrollPane(detailsPanel);

        detailsScroll.setFitToWidth(true);
        detailsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        detailsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        detailsScroll.setPrefWidth(360);
        detailsScroll.setMinWidth(320);
        detailsScroll.setPrefHeight(420);
        detailsScroll.setMinHeight(390);
        detailsScroll.getStyleClass().add("details-scroll-pane");

        detailsScroll.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;"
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

        area.setPrefHeight(430);
        area.setMinHeight(400);
        area.setSpacing(18);

        HBox.setHgrow(tableSection, Priority.ALWAYS);

        area.getChildren().addAll(
            tableSection,
            detailsScroll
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

        Label label = new Label(LanguageManager.get("adminClaims.notSelected"));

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
            showError(LanguageManager.get("adminClaims.accessDenied"), LanguageManager.get("adminClaims.accessRequired"));
            return;
        }

        claimsTable.setPlaceholder(
            new Label(LanguageManager.get("adminClaims.loadingClaims"))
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
                new Label(LanguageManager.get("adminClaims.couldNotLoad"))
            );

            task.getException().printStackTrace();

            showError(
                LanguageManager.get("adminClaims.loadingError"),
                LanguageManager.get("adminClaims.retrieveError")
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
                LanguageManager.get("adminClaims.allStatuses").equals(selectedStatus)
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
                ? LanguageManager.get("adminClaims.unknown")
                : safeText(claim.getFoundReport().getTitle())
        );

        claimantValue.setText(
            claim.getClaimant() == null
                ? LanguageManager.get("adminClaims.unknown")
                : safeText(claim.getClaimant().getFullName())
        );

        emailValue.setText(
            claim.getClaimant() == null
                ? LanguageManager.get("adminClaims.notAvailable")
                : safeText(claim.getClaimant().getEmail())
        );

        statusValue.setText(formatStatus(claim.getStatus()));

        submittedValue.setText(
            claim.getSubmittedAt() == null
                ? LanguageManager.get("adminClaims.unknown")
                : claim.getSubmittedAt().format(
                    DateTimeFormatter.ofPattern(
                        LanguageManager.isArabic()
                            ? "d MMMM yyyy، hh:mm a"
                            : "MMMM d, yyyy 'at' hh:mm a",
                        Locale.forLanguageTag(LanguageManager.getCurrentLanguage())
                    )
                )
        );

        reviewerValue.setText(
            claim.getReviewer() == null
                ? LanguageManager.get("adminClaims.notAssigned")
                : safeText(claim.getReviewer().getFullName())
        );

        evidenceArea.setText(
            safeText(claim.getEvidenceDescription())
        );

        attachmentValue.setText(
            claim.getEvidenceFilePath() == null
                || claim.getEvidenceFilePath().isBlank()
                    ? LanguageManager.get("adminClaims.noAttachment")
                    : claim.getEvidenceFilePath()
        );

        reasonArea.clear();

        updateActionButtons();
    }

    private void clearDetails() {

        selectedClaim = null;

        itemValue.setText(LanguageManager.get("adminClaims.notSelected"));
        claimantValue.setText(LanguageManager.get("adminClaims.notSelected"));
        emailValue.setText(LanguageManager.get("adminClaims.notSelected"));
        statusValue.setText(LanguageManager.get("adminClaims.notSelected"));
        submittedValue.setText(LanguageManager.get("adminClaims.notSelected"));
        reviewerValue.setText(LanguageManager.get("adminClaims.notSelected"));
        attachmentValue.setText(LanguageManager.get("adminClaims.notSelected"));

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
            LanguageManager.get("adminClaims.startingReview"),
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
                LanguageManager.get("adminClaims.missingReason"),
                LanguageManager.get("adminClaims.approveReasonRequired")
            );
            return;
        }

        performAction(
            LanguageManager.get("adminClaims.approving"),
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
                LanguageManager.get("adminClaims.missingReason"),
                LanguageManager.get("adminClaims.rejectReasonRequired")
            );
            return;
        }

        performAction(
            LanguageManager.get("adminClaims.rejecting"),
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

        boolean confirmed = AppDialog.showConfirmation(
            LanguageManager.get("adminClaims.confirmReturn"),
            LanguageManager.get("adminClaims.markReturnedQuestion")
                + "\n\n"
                + LanguageManager.get("adminClaims.returnConfirmation")
        );

        if (!confirmed) {
            return;
        }

        performAction(
            LanguageManager.get("adminClaims.updatingReturn"),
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

                operationLabel.setText(LanguageManager.get("adminClaims.operationCompleted"));

                showMessage(
                    LanguageManager.get("adminClaims.success"),
                    LanguageManager.get("adminClaims.updateSuccess")
                );

                loadClaims();

            } else {

                operationLabel.setText(LanguageManager.get("adminClaims.noChanges"));

                updateActionButtons();
            }
        });

        task.setOnFailed(event -> {

            Throwable error = task.getException();

            operationLabel.setText(LanguageManager.get("adminClaims.operationFailed"));

            updateActionButtons();

            showError(
                LanguageManager.get("adminClaims.operationFailed"),
                error == null || error.getMessage() == null
                    ? LanguageManager.get("adminClaims.updateError")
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
                    LanguageManager.get("adminClaims.navigation"),
                    LanguageManager.get("adminClaims.notAvailableScreen")
                );
        }
    }

    // =========================================
    // HELPERS
    // =========================================

    private String formatStatus(ClaimStatus status) {

        if (status == null) {
            return LanguageManager.get("adminClaims.unknown");
        }

        return switch (status) {
            case PENDING -> LanguageManager.get("adminClaims.pending");
            case UNDER_REVIEW -> LanguageManager.get("adminClaims.underReview");
            case APPROVED -> LanguageManager.get("adminClaims.approved");
            case REJECTED -> LanguageManager.get("adminClaims.rejected");
            case RETURNED -> LanguageManager.get("adminClaims.returned");
        };
    }

    private String safeText(String value) {

        return value == null || value.isBlank()
            ? LanguageManager.get("adminClaims.notSpecified")
            : value;
    }

    private void showMessage(String title, String message) {
        AppDialog.showInfo(title, message);
    }

    private void showError(String title, String message) {
        AppDialog.showError(title, message);
    }

    public BorderPane getView() {
        return root;
    }
}
