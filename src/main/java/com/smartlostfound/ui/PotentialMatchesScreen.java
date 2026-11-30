
package com.smartlostfound.ui;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.*;
import com.smartlostfound.service.ItemReportService;
import com.smartlostfound.service.MatchingService;
import com.smartlostfound.task.MatchingTask;
import com.smartlostfound.util.KeyboardNavigation;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;

public class PotentialMatchesScreen {

    private final Stage stage;

    private BorderPane root;

    private final ItemReportService reportService =
            new ItemReportService();

    private final MatchingService matchingService =
            new MatchingService();

    private ComboBox<ItemReport> reportSelector;
    private Button findButton;
    private Label statusLabel;
    private ProgressIndicator progressIndicator;

    private VBox matchesContainer;

    private boolean matching = false;

    private List<MatchResult> currentMatches = List.of();
    private ItemReport currentSelectedReport;
    private int currentMatchIndex = 0;

    public PotentialMatchesScreen(Stage stage) {
        this.stage = stage;
        createUI();
        loadMyReports();
    }

    // =========================================
    // CREATE UI
    // =========================================

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        Sidebar sidebar = new Sidebar(
                "Potential Matches",
                this::handleNavigation
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(22);

        content.setPadding(
                new Insets(35, 40, 30, 40)
        );

        // Header
        Label title = new Label("Potential Matches");

        title.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
                "Discover items that could match your lost or found reports."
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Selection card
        VBox selectionCard = new VBox(15);

        selectionCard.setPadding(new Insets(22));

        selectionCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 12;"
        );

        Label selectionTitle = new Label("Choose Your Report");

        selectionTitle.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label selectionDescription = new Label(
                "Select one of your reports to find similar items."
        );

        selectionDescription.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;"
        );

        reportSelector = new ComboBox<>();

        reportSelector.setPromptText("Select a lost or found report");
        reportSelector.setMaxWidth(Double.MAX_VALUE);
        reportSelector.setPrefHeight(42);

        reportSelector.setConverter(new StringConverter<>() {

            @Override
            public String toString(ItemReport report) {

                if (report == null) {
                    return "";
                }

                String type = report instanceof LostReport
                        ? "LOST"
                        : "FOUND";

                return "[" + type + "] "
                        + report.getTitle()
                        + " — "
                        + (report.getLocation() == null
                                ? "Unknown location"
                                : report.getLocation());
            }

            @Override
            public ItemReport fromString(String value) {
                return null;
            }
        });

        findButton = new Button("✧  Find Matches");

        findButton.setPrefHeight(42);
        findButton.setPrefWidth(155);
        findButton.setDisable(true);

        findButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        findButton.setOnMouseEntered(e ->
                findButton.setStyle(
                        "-fx-background-color: #245747;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
                )
        );

        findButton.setOnMouseExited(e ->
                findButton.setStyle(
                        "-fx-background-color: #183D32;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
                )
        );

        findButton.setOnAction(e -> findMatches());

        reportSelector.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        findButton.setDisable(newValue == null || matching)
        );

        HBox selectionRow = new HBox(12, reportSelector, findButton);
        selectionRow.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(reportSelector, Priority.ALWAYS);

        statusLabel = new Label("Loading your reports...");

        statusLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;"
        );

        progressIndicator = new ProgressIndicator();

        progressIndicator.setMaxSize(22, 22);
        progressIndicator.setVisible(false);
        progressIndicator.setManaged(false);

        HBox statusRow = new HBox(9, progressIndicator, statusLabel);
        statusRow.setAlignment(Pos.CENTER_LEFT);

        selectionCard.getChildren().addAll(
                selectionTitle,
                selectionDescription,
                selectionRow,
                statusRow
        );

        // Results section
        HBox resultsHeader = new HBox();

        Label resultsTitle = new Label("Best Match Comparison");

        resultsTitle.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        resultsHeader.getChildren().add(resultsTitle);

        matchesContainer = new VBox(16);

        showInitialState();

        content.getChildren().addAll(
                header,
                selectionCard,
                resultsHeader,
                matchesContainer
        );

        ScrollPane pageScroll = new ScrollPane(content);

        pageScroll.setFitToWidth(true);
        pageScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );
        pageScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        pageScroll.setStyle(
                "-fx-background: #F5F3EC;" +
                "-fx-background-color: transparent;"
        );

        root.setCenter(pageScroll);

        // Keyboard navigation
        KeyboardNavigation.enable(
                root,
                List.copyOf(sidebar.getNavigationButtons())
        );
    }

    // =========================================
    // LOAD CURRENT USER REPORTS
    // =========================================

    private void loadMyReports() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            statusLabel.setText("Please log in again.");
            return;
        }

        Task<List<ItemReport>> task = new Task<>() {

            @Override
            protected List<ItemReport> call() throws Exception {

                return reportService.findByReporter(
                        currentUser.getId(),
                        currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            List<ItemReport> reports = task.getValue();

            reportSelector.getItems().setAll(reports);

            if (reports.isEmpty()) {

                statusLabel.setText(
                        "You haven't submitted any reports yet."
                );

                showEmptyState(
                        "No Reports Available",
                        "Submit a lost or found report before searching for matches."
                );

                return;
            }

            reportSelector.getSelectionModel().selectFirst();

            statusLabel.setText(
                    reports.size() + " of your reports are available."
            );

            findButton.setDisable(false);
        });

        task.setOnFailed(event -> {

            statusLabel.setText("Could not load your reports.");

            showEmptyState(
                    "Unable to Load Reports",
                    "Please check your connection and try again."
            );

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(
                task,
                "potential-matches-report-loader"
        );

        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // FIND MATCHES
    // =========================================

    private void findMatches() {

        ItemReport selectedReport =
                reportSelector.getValue();

        User currentUser = AppSession.getCurrentUser();

        if (selectedReport == null || currentUser == null) {
            return;
        }

        matching = true;

        findButton.setDisable(true);

        progressIndicator.setVisible(true);
        progressIndicator.setManaged(true);

        statusLabel.setText("Finding potential matches...");

        matchesContainer.getChildren().clear();

        Label loadingLabel = new Label(
                "Comparing reports and calculating similarity scores..."
        );

        loadingLabel.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 12px;"
        );

        matchesContainer.getChildren().add(loadingLabel);

        MatchingTask task = new MatchingTask(
                matchingService,
                selectedReport.getId(),
                currentUser,
                selectedReport instanceof LostReport
        );

        task.setOnSucceeded(event -> {

            matching = false;

            progressIndicator.setVisible(false);
            progressIndicator.setManaged(false);

            findButton.setDisable(
                    reportSelector.getValue() == null
            );

            List<MatchResult> results = task.getValue();

            if (results == null || results.isEmpty()) {

                statusLabel.setText("Matching completed.");

                showEmptyState(
                        "No Potential Matches Found",
                        "We couldn't find similar reports yet. "
                        + "You can try again later when more items are reported."
                );

                return;
            }

            statusLabel.setText(
                    results.size() + " potential matches found."
            );

            displayMatches(selectedReport, results);
        });

        task.setOnFailed(event -> {

            matching = false;

            progressIndicator.setVisible(false);
            progressIndicator.setManaged(false);

            findButton.setDisable(
                    reportSelector.getValue() == null
            );

            statusLabel.setText("Matching failed.");

            showEmptyState(
                    "Something Went Wrong",
                    "We couldn't calculate matches. Please try again."
            );

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(
                task,
                "potential-matches-worker"
        );

        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // DISPLAY MATCH RESULTS
    // =========================================

    
    private void displayMatches(
            ItemReport selectedReport,
            List<MatchResult> results) {

        if (results == null || results.isEmpty()) {
            showEmptyState(
                    "No Potential Matches Found",
                    "We couldn't find similar reports yet."
            );
            return;
        }

        currentSelectedReport = selectedReport;
        currentMatches = results;
        currentMatchIndex = 0;

        showCurrentMatch();
    }

    private void showCurrentMatch() {

        if (currentMatches.isEmpty()) {
            return;
        }

        MatchResult bestMatch =
                currentMatches.get(currentMatchIndex);

        ItemReport candidate =
                currentSelectedReport instanceof LostReport
                        ? bestMatch.getFoundReport()
                        : bestMatch.getLostReport();

        if (candidate == null) {
            showEmptyState(
                    "Report Unavailable",
                    "This matching report is no longer available."
            );
            return;
        }

        statusLabel.setText(
                "Showing match " + (currentMatchIndex + 1)
                        + " of " + currentMatches.size()
        );

        matchesContainer.getChildren().clear();

        VBox comparison = createComparisonView(
                currentSelectedReport,
                candidate,
                bestMatch
        );

        HBox pagination = createPagination();

        matchesContainer.getChildren().addAll(
                comparison,
                pagination
        );

        FadeTransition fade = new FadeTransition(
                Duration.millis(250),
                comparison
        );

        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private HBox createPagination() {

        Button previousButton = new Button("← Previous");
        Button nextButton = new Button("Next →");

        stylePaginationButton(previousButton);
        stylePaginationButton(nextButton);

        previousButton.setDisable(currentMatchIndex == 0);

        nextButton.setDisable(
                currentMatchIndex >= currentMatches.size() - 1
        );

        previousButton.setOnAction(event -> {

            if (currentMatchIndex > 0) {
                currentMatchIndex--;
                showCurrentMatch();
            }
        });

        nextButton.setOnAction(event -> {

            if (currentMatchIndex < currentMatches.size() - 1) {
                currentMatchIndex++;
                showCurrentMatch();
            }
        });

        Label pageIndicator = new Label(
                (currentMatchIndex + 1)
                        + " / " + currentMatches.size()
        );

        pageIndicator.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #245747;"
        );

        HBox pagination = new HBox(
                15,
                previousButton,
                pageIndicator,
                nextButton
        );

        pagination.setAlignment(Pos.CENTER);
        pagination.setPadding(new Insets(8, 0, 15, 0));

        return pagination;
    }

    private void stylePaginationButton(Button button) {

        button.setPrefSize(115, 38);

        button.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        button.setOnMouseEntered(event -> {

            if (!button.isDisabled()) {
                button.setStyle(
                        "-fx-background-color: #245747;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
                );
            }
        });

        button.setOnMouseExited(event -> {

            if (!button.isDisabled()) {
                button.setStyle(
                        "-fx-background-color: #183D32;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
                );
            }
        });
    }


    private VBox createComparisonView(
            ItemReport selectedReport,
            ItemReport candidate,
            MatchResult result) {

        VBox comparison = new VBox(22);

        comparison.setPadding(new Insets(22));

        comparison.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 14;"
        );

        // Top heading
        Label heading = new Label("Your Report vs. Best Match");

        heading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
                "The most similar report found by our matching engine."
        );

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(6, heading, subtitle);

        // Two report cards
        VBox yourCard = createReportSummaryCard(
                selectedReport,
                "YOUR REPORT",
                "#EAF1EC"
        );

        VBox matchCard = createReportSummaryCard(
                candidate,
                "TOP POTENTIAL MATCH",
                "#F5F0E5"
        );

        HBox cards = new HBox(16, yourCard, matchCard);

        cards.setAlignment(Pos.CENTER);

        HBox.setHgrow(yourCard, Priority.ALWAYS);
        HBox.setHgrow(matchCard, Priority.ALWAYS);

        yourCard.setMaxWidth(Double.MAX_VALUE);
        matchCard.setMaxWidth(Double.MAX_VALUE);

        // Similarity score
        double score = result.getTotalScore();

        Label scoreValue = new Label(
                String.format(Locale.ROOT, "%.1f%%", score)
        );

        scoreValue.setStyle(
                "-fx-font-size: 34px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #245747;"
        );

        Label scoreTitle = new Label("SIMILARITY SCORE");

        scoreTitle.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #78877F;"
        );

        VBox scoreBox = new VBox(3, scoreValue, scoreTitle);

        scoreBox.setAlignment(Pos.CENTER);

        scoreBox.setPadding(new Insets(15));

        scoreBox.setStyle(
                "-fx-background-color: #F5F3EC;" +
                "-fx-background-radius: 12;"
        );

        // Explanation
        Label explanationTitle = new Label("Why this match?");

        explanationTitle.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label explanation = new Label(
                result.getExplanation() == null
                        ? "No explanation available."
                        : result.getExplanation()
        );

        explanation.setWrapText(true);

        explanation.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;" +
                "-fx-line-spacing: 3px;"
        );

        VBox explanationBox = new VBox(
                8,
                explanationTitle,
                explanation
        );

        // Score breakdown
        VBox breakdown = createScoreBreakdown(
                result.getScoreBreakdown()
        );

        // View full report
        Button viewButton = new Button("View Full Report  →");

        viewButton.setPrefHeight(42);
        viewButton.setPrefWidth(175);

        viewButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        viewButton.setOnMouseEntered(e ->
                viewButton.setStyle(
                        "-fx-background-color: #245747;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
                )
        );

        viewButton.setOnMouseExited(e ->
                viewButton.setStyle(
                        "-fx-background-color: #183D32;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
                )
        );

        viewButton.setOnAction(event -> {

            String returnPage = candidate instanceof FoundReport
                    ? "Found Items"
                    : "Lost Items";

            ItemDetailsScreen detailsScreen =
                    new ItemDetailsScreen(
                            stage,
                            candidate,
                            returnPage
                    );

            stage.getScene().setRoot(
                    detailsScreen.getView()
            );
        });

        HBox actionRow = new HBox(viewButton);

        actionRow.setAlignment(Pos.CENTER_RIGHT);

        Label disclaimer = new Label(
                "A similarity score is only an indication. "
                + "It does not prove ownership."
        );

        disclaimer.setWrapText(true);

        disclaimer.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-text-fill: #78877F;"
        );

        comparison.getChildren().addAll(
                header,
                cards,
                scoreBox,
                new Separator(),
                explanationBox,
                breakdown,
                disclaimer,
                actionRow
        );

        return comparison;
    }


    private VBox createReportSummaryCard(
            ItemReport report,
            String badgeText,
            String badgeBackground) {

        VBox card = new VBox(12);

        card.setPadding(new Insets(18));

        card.setStyle(
                "-fx-background-color: #FAFAF7;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 12;"
        );

        Label badge = new Label(badgeText);

        badge.setStyle(
                "-fx-background-color: " + badgeBackground + ";" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 6 9;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;"
        );

        Label title = new Label(safeText(report.getTitle()));

        title.setWrapText(true);

        title.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label type = new Label(
                report instanceof LostReport
                        ? "Lost Item"
                        : "Found Item"
        );

        type.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;"
        );

        Separator separator = new Separator();

        Label category = createInfoLabel(
                "Category",
                report.getCategory() == null
                        ? "Not specified"
                        : report.getCategory().getName()
        );

        Label color = createInfoLabel(
                "Color",
                report.getColor()
        );

        Label brand = createInfoLabel(
                "Brand",
                report.getBrand()
        );

        Label location = createInfoLabel(
                "Location",
                report.getLocation()
        );

        Label date = createInfoLabel(
                report instanceof LostReport
                        ? "Date Lost"
                        : "Date Found",
                report.getItemDate() == null
                        ? "Not specified"
                        : report.getItemDate().toString()
        );

        Label description = new Label(
                safeText(report.getDescription())
        );

        description.setWrapText(true);
        description.setMaxHeight(65);

        description.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;"
        );

        card.getChildren().addAll(
                badge,
                title,
                type,
                separator,
                category,
                color,
                brand,
                location,
                date,
                description
        );

        return card;
    }




    // =========================================
    // CREATE MATCH CARD
    // =========================================

    private VBox createMatchCard(
            MatchResult result,
            ItemReport candidate) {

        VBox card = new VBox(15);

        card.setPadding(new Insets(22));

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 12;" +
                "-fx-border-width: 1px;"
        );

        // Match heading
        Label itemTitle = new Label(
                candidate.getTitle() == null
                        ? "Untitled Report"
                        : candidate.getTitle()
        );

        itemTitle.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        String reportType = candidate instanceof FoundReport
                ? "FOUND ITEM"
                : "LOST ITEM";

        Label typeLabel = new Label(reportType);

        typeLabel.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 6 10;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        double score = result.getTotalScore();

        Label scoreLabel = new Label(
                String.format(Locale.ROOT, "%.0f%% Match", score)
        );

        String scoreColor = score >= 75
                ? "#245747"
                : score >= 50
                        ? "#B27B2F"
                        : "#78877F";

        scoreLabel.setStyle(
                "-fx-background-color: #F5F3EC;" +
                "-fx-text-fill: " + scoreColor + ";" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 7 11;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;"
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox heading = new HBox(
                10,
                itemTitle,
                spacer,
                scoreLabel
        );

        heading.setAlignment(Pos.CENTER_LEFT);

        HBox labels = new HBox(9, typeLabel);
        labels.setAlignment(Pos.CENTER_LEFT);

        // Report information
        Label category = createInfoLabel(
                "Category",
                candidate.getCategory() == null
                        ? "Not specified"
                        : candidate.getCategory().getName()
        );

        Label location = createInfoLabel(
                "Location",
                candidate.getLocation()
        );

        Label date = createInfoLabel(
                candidate instanceof FoundReport
                        ? "Date Found"
                        : "Date Lost",
                candidate.getItemDate() == null
                        ? "Not specified"
                        : candidate.getItemDate().toString()
        );

        HBox information = new HBox(30, category, location, date);

        // Explanation
        Label explanationTitle = new Label("Why this match?");

        explanationTitle.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label explanation = new Label(
                result.getExplanation() == null
                        ? "No explanation available."
                        : result.getExplanation()
        );

        explanation.setWrapText(true);

        explanation.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;" +
                "-fx-line-spacing: 3px;"
        );

        VBox explanationSection = new VBox(
                7,
                explanationTitle,
                explanation
        );

        // Score breakdown
        VBox breakdown = createScoreBreakdown(
                result.getScoreBreakdown()
        );

        // View report button
        Button viewButton = new Button("View Report  →");

        viewButton.setPrefHeight(37);

        viewButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
        );

        viewButton.setOnAction(event -> {

            String returnPage = candidate instanceof FoundReport
                    ? "Found Items"
                    : "Lost Items";

            ItemDetailsScreen detailsScreen =
                    new ItemDetailsScreen(
                            stage,
                            candidate,
                            returnPage
                    );

            stage.getScene().setRoot(
                    detailsScreen.getView()
            );
        });

        HBox buttonRow = new HBox(viewButton);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(
                heading,
                labels,
                new Separator(),
                information,
                new Separator(),
                explanationSection,
                breakdown,
                buttonRow
        );

        return card;
    }

    // =========================================
    // SCORE BREAKDOWN
    // =========================================

    private VBox createScoreBreakdown(
            Map<String, Double> breakdown) {

        VBox section = new VBox(9);

        Label title = new Label("Score Breakdown");

        title.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        section.getChildren().add(title);

        if (breakdown == null || breakdown.isEmpty()) {

            Label unavailable = new Label(
                    "Score details are unavailable."
            );

            unavailable.setStyle(
                    "-fx-text-fill: #78877F;" +
                    "-fx-font-size: 11px;"
            );

            section.getChildren().add(unavailable);

            return section;
        }

        for (Map.Entry<String, Double> entry
                : breakdown.entrySet()) {

            String factor = formatFactor(entry.getKey());

            Double value = entry.getValue();

            String contribution = value == null
                    ? "N/A"
                    : String.format(
                            Locale.ROOT,
                            "%.1f pts",
                            value
                    );

            Label factorLabel = new Label(factor);

            factorLabel.setStyle(
                    "-fx-font-size: 11px;" +
                    "-fx-text-fill: #64776C;"
            );

            Region spacer = new Region();

            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label valueLabel = new Label(contribution);

            valueLabel.setStyle(
                    "-fx-font-size: 11px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #245747;"
            );

            HBox row = new HBox(
                    factorLabel,
                    spacer,
                    valueLabel
            );

            row.setAlignment(Pos.CENTER_LEFT);

            section.getChildren().add(row);
        }

        return section;
    }

    // =========================================
    // INFORMATION LABEL
    // =========================================

    private Label createInfoLabel(
            String heading,
            String value) {

        Label label = new Label(
                heading + "\n" + safeText(value)
        );

        label.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #64776C;" +
                "-fx-line-spacing: 5px;"
        );

        label.setWrapText(true);

        return label;
    }

    // =========================================
    // EMPTY STATES
    // =========================================

    private void showInitialState() {

        showEmptyState(
                "Ready to Find Matches?",
                "Select one of your reports above and let the matching "
                + "engine search for similar items."
        );
    }

    private void showEmptyState(
            String titleText,
            String descriptionText) {

        matchesContainer.getChildren().clear();

        VBox emptyState = new VBox(12);

        emptyState.setAlignment(Pos.CENTER);
        emptyState.setPadding(new Insets(45));

        Label icon = new Label("✧");

        icon.setStyle(
                "-fx-text-fill: #D6AA57;" +
                "-fx-font-size: 38px;"
        );

        Label title = new Label(titleText);

        title.setStyle(
                "-fx-text-fill: #183D32;" +
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;"
        );

        Label description = new Label(descriptionText);

        description.setWrapText(true);
        description.setMaxWidth(420);
        description.setAlignment(Pos.CENTER);

        description.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 12px;" +
                "-fx-text-alignment: center;"
        );

        emptyState.getChildren().addAll(
                icon,
                title,
                description
        );

        matchesContainer.getChildren().add(emptyState);
    }

    // =========================================
    // HELPERS
    // =========================================

    private String safeText(String value) {

        return value == null || value.isBlank()
                ? "Not specified"
                : value;
    }

    private String formatFactor(String value) {

        if (value == null || value.isBlank()) {
            return "Other";
        }

        String formatted = value.replace("_", " ")
                .replace("-", " ");

        return formatted.substring(0, 1).toUpperCase(Locale.ROOT)
                + formatted.substring(1);
    }

    // =========================================
    // NAVIGATION
    // =========================================

    private void handleNavigation(String page) {

        switch (page) {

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

            case "Potential Matches":
                return;
                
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

            case "Notifications":
                NotificationsScreen notifications =
                        new NotificationsScreen(stage);

                stage.getScene().setRoot(notifications.getView());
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
            case "Favorites":
                FavoritesScreen favorites = new FavoritesScreen(stage);
                stage.getScene().setRoot(favorites.getView());
                break;
        }
    }

    public Parent getView() {
        return root;
    }
}
