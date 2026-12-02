
package com.smartlostfound.ui;

import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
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

import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.User;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.app.AppSession;

import javafx.scene.image.ImageView;
import com.smartlostfound.model.UserPreferences;
import com.smartlostfound.service.UserPreferencesService;
import javafx.concurrent.Task;

import com.smartlostfound.service.ItemReportService;
import javafx.scene.control.ButtonType;
import java.util.Optional;

import com.smartlostfound.util.ImageLoader;

import java.io.File;
import java.io.IOException;

import javafx.scene.image.WritableImage;
import javafx.stage.FileChooser;

import com.google.zxing.WriterException;
import com.smartlostfound.service.QRCodeService;
import com.smartlostfound.service.FavoriteReportService;
import javafx.geometry.NodeOrientation;
import javafx.scene.Parent;
import com.smartlostfound.util.LanguageManager;

public class ItemDetailsScreen {

    private String returnTo;
    private ItemReport report;
    private final UserPreferencesService preferencesService =
            new UserPreferencesService();
    private final ItemReportService itemReportService =
        new ItemReportService();

    private Label reporterNameValue;

    private Stage stage;
    private BorderPane root;

    private final QRCodeService qrCodeService = new QRCodeService();
    private WritableImage qrCodeImage;
    private final FavoriteReportService favoriteService =
            new FavoriteReportService();

    public ItemDetailsScreen(
            Stage stage,
            ItemReport report,
            String returnTo) {

        this.stage = stage;
        this.report = report;
        this.returnTo = returnTo;

        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        String activePage = report instanceof FoundReport
            ? "Found Items"
            : "Lost Items";

        Sidebar sidebar = new Sidebar(
            activePage,
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Back button
        Button backButton = new Button(
            "<  Back to " + activePage
        );
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 12px;" +
            "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {

            if (returnTo.equals("Found Items")) {

                FoundItemsScreen foundItems = new FoundItemsScreen(stage);
                stage.getScene().setRoot(foundItems.getView());

            } else {

                LostItemsScreen lostItems = new LostItemsScreen(stage);
                stage.getScene().setRoot(lostItems.getView());
            }
        });

        // Page title
        Label title = new Label("Item Details");
        title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "View the complete information about this reported item."
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Main details card
        VBox detailsCard = new VBox(20);
        detailsCard.setPadding(new Insets(25));
        detailsCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 12;"
        );

       Label itemName = new Label(report.getTitle());

        itemName.setStyle(
            "-fx-font-size: 23px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label category = new Label(
            report.getCategory() == null
                ? "Uncategorized"
                : safeText(report.getCategory().getName())
        );

        category.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 6 10;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        Label status = new Label(formatStatus(report));

        status.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 5;" +
            "-fx-padding: 6 10;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        HBox labels = new HBox(10, category, status);
        labels.setAlignment(Pos.CENTER_LEFT);

        VBox itemHeading = new VBox(12, itemName, labels);

        VBox imagePlaceholder = createPhotoView();

        imagePlaceholder.setAlignment(Pos.CENTER);
        imagePlaceholder.setPrefSize(300, 240);
        imagePlaceholder.setMinSize(250, 200);

        imagePlaceholder.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 10;"
        );


        // Description
        Label descriptionTitle = createSectionTitle("Description");

        Label description = new Label(
            safeText(report.getDescription())
        );

        description.setWrapText(true);
        description.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #64776C;" +
            "-fx-line-spacing: 4px;"
        );

        VBox descriptionSection = new VBox(
            10,
            descriptionTitle,
            description
        );

        // Item information
        Label informationTitle = createSectionTitle("Item Information");

        VBox informationGrid = new VBox(15);

        String dateLabel = report instanceof FoundReport
            ? "Date Found"
            : "Date Lost";

        String dateValue = report.getItemDate() == null
            ? "Not specified"
            : report.getItemDate().toString();

        HBox row1 = createInformationRow(
            "Color",
            safeText(report.getColor()),
            "Brand",
            safeText(report.getBrand())
        );

        HBox row2 = createInformationRow(
            dateLabel,
            dateValue,
            "Location",
            safeText(report.getLocation())
        );

        VBox reportTypeCell = createInformationCell(
                "Report Type",
                report instanceof FoundReport
                        ? "Found Item"
                        : "Lost Item"
        );

        VBox reportedByCell = createInformationCell(
                "Reported By",
                "Loading..."
        );

        reporterNameValue = (Label) reportedByCell.getChildren().get(1);

        HBox row3 = new HBox(25, reportTypeCell, reportedByCell);

        HBox.setHgrow(reportTypeCell, Priority.ALWAYS);
        HBox.setHgrow(reportedByCell, Priority.ALWAYS);

        informationGrid.getChildren().setAll(row1, row2, row3);

        VBox locationMapSection = null;

        if (report.getLatitude() != null &&
                report.getLongitude() != null &&
                Double.isFinite(report.getLatitude()) &&
                Double.isFinite(report.getLongitude()) &&
                report.getLatitude() >= -90 &&
                report.getLatitude() <= 90 &&
                report.getLongitude() >= -180 &&
                report.getLongitude() <= 180) {

            Label mapTitle = createSectionTitle("Approximate Location");

            MapLocationView locationMap = new MapLocationView(
                    report.getLatitude(),
                    report.getLongitude()
            );

            locationMapSection = new VBox(12, mapTitle, locationMap);
        }

        // Distinguishing features
        Label featuresTitle = createSectionTitle(
            "Distinguishing Features"
        );

        Label features = new Label(
            safeText(report.getDistinguishingFeatures())
        );

        features.setWrapText(true);
        features.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #64776C;"
        );

        VBox featuresSection = new VBox(
            10,
            featuresTitle,
            features
        );
        VBox qrCodeSection = createQRCodeSection();

        // Action buttons

        Button editButton = new Button("Edit Report");
        editButton.setPrefSize(115, 42);
        editButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        Button deleteButton = new Button("Delete Report");
        deleteButton.setPrefSize(120, 42);
        deleteButton.setStyle(
            "-fx-background-color: #FCEEEE;" +
            "-fx-text-fill: #B54747;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        // Only the report owner can edit or delete it.
        User currentUser = AppSession.getCurrentUser();

        boolean isOwner =
            currentUser != null &&
            report.getReporter() != null &&
            currentUser.getId() == report.getReporter().getId();

        editButton.setVisible(isOwner);
        editButton.setManaged(isOwner);

        deleteButton.setVisible(isOwner);
        deleteButton.setManaged(isOwner);

        editButton.setOnAction(e -> {
            EditReportScreen editScreen =
                new EditReportScreen(stage, report, returnTo);

            stage.getScene().setRoot(editScreen.getView());
        });

        deleteButton.setOnAction(e -> deleteReport());

        Button claimButton = new Button("Submit a Claim");

        claimButton.setPrefSize(145, 42);
        claimButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        boolean canSubmitClaim =
            report instanceof FoundReport &&
            currentUser != null &&
            report.getReporter() != null &&
            report.getReporter().getId() != currentUser.getId();

        claimButton.setVisible(canSubmitClaim);
        claimButton.setManaged(canSubmitClaim);

        claimButton.setOnAction(e -> {
            ClaimSubmissionScreen claimScreen =
                new ClaimSubmissionScreen(stage, report, returnTo);

            stage.getScene().setRoot(claimScreen.getView());
        });

        Button viewClaimsButton = new Button("View Claims");

        viewClaimsButton.setPrefSize(120, 42);

        viewClaimsButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        boolean canViewClaims =
            report instanceof FoundReport && isOwner;

        viewClaimsButton.setVisible(canViewClaims);
        viewClaimsButton.setManaged(canViewClaims);

        viewClaimsButton.setOnAction(e -> {

            FoundReportClaimsScreen screen =
                new FoundReportClaimsScreen(
                    stage,
                    report.getId(),
                    report.getTitle()
                );

            stage.getScene().setRoot(screen.getView());
        });

        Button favoriteButton = new Button(LanguageManager.get("details.favoriteSave"));

        favoriteButton.setPrefSize(165, 42);

        favoriteButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        User favoriteUser = AppSession.getCurrentUser();

        favoriteButton.setDisable(favoriteUser == null);

        favoriteButton.setOnAction(e ->
            toggleFavorite(favoriteButton)
        );

        // Load the current favorite state from the database.
        if (favoriteUser != null) {

            Task<Boolean> favoriteTask = new Task<>() {

                @Override
                protected Boolean call() throws Exception {
                    return favoriteService.isFavorite(
                        report.getId(),
                        favoriteUser
                    );
                }
            };

            favoriteTask.setOnSucceeded(event -> {
                updateFavoriteButton(
                    favoriteButton,
                    favoriteTask.getValue()
                );

                favoriteButton.setDisable(false);
            });

            favoriteTask.setOnFailed(event -> {
                favoriteButton.setDisable(false);

                favoriteTask.getException().printStackTrace();

                showMessage(
                    "Favorites",
                    "Could not load the favorite status."
                );
            });

            Thread favoriteThread = new Thread(
                favoriteTask,
                "favorite-status-loader"
            );

            favoriteThread.setDaemon(true);
            favoriteThread.start();
        }

        HBox actions = new HBox(
            12,
            favoriteButton,
            editButton,
            deleteButton,
            claimButton,
            viewClaimsButton
        );

        actions.setAlignment(Pos.CENTER_RIGHT);

        detailsCard.getChildren().addAll(
            itemHeading,
            imagePlaceholder,
            descriptionSection,
            informationTitle,
            informationGrid
        );

        if (locationMapSection != null) {
            detailsCard.getChildren().add(locationMapSection);
        }

        if (qrCodeSection != null) {
            detailsCard.getChildren().add(qrCodeSection);
        }

        detailsCard.getChildren().addAll(
            featuresSection,
            actions
        );

        content.getChildren().addAll(
            backButton,
            header,
            detailsCard
        );

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        // Apply the selected language to the complete screen.
        root.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

        // ScrollPane stores its content as a property rather than as a
        // normal child in the scene graph. Translate the content directly;
        // translating only the root would miss most of this screen.
        applyTranslations(content);
        applyTranslations(root);

        // Keyboard navigation
        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );

        loadReporterPrivacy();
    }

    private VBox createQRCodeSection() {

        String referenceCode = report.getReferenceCode();

        if (referenceCode == null || referenceCode.isBlank()) {
            return null;
        }

        Label sectionTitle = createSectionTitle("Report Reference & QR Code");

        Label referenceLabel = new Label(referenceCode);
        referenceLabel.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #245747;"
        );

        ImageView qrImageView = new ImageView();

        qrImageView.setFitWidth(180);
        qrImageView.setFitHeight(180);
        qrImageView.setPreserveRatio(true);
        qrImageView.setSmooth(false);

        try {
            qrCodeImage = qrCodeService.generateQRCode(report);
            qrImageView.setImage(qrCodeImage);

        } catch (WriterException e) {
            e.printStackTrace();

            Label errorLabel = new Label("Could not generate QR code.");
            errorLabel.setStyle("-fx-text-fill: #B54747;");

            return new VBox(10, sectionTitle, referenceLabel, errorLabel);
        }

        Label explanation = new Label(
            "Scan this QR code using your phone camera to view the report details."
        );

        explanation.setWrapText(true);
        explanation.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        Button saveButton = new Button("Save QR Code");

        saveButton.setPrefSize(140, 38);
        saveButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        saveButton.setOnAction(event -> saveQRCode());

        VBox section = new VBox(
            12,
            sectionTitle,
            referenceLabel,
            qrImageView,
            explanation,
            saveButton
        );

        section.setAlignment(Pos.CENTER_LEFT);

        return section;
    }


    private void saveQRCode() {

        if (qrCodeImage == null) {
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle(
            LanguageManager.get("details.saveQRTitle")
        );
        fileChooser.setInitialFileName(
            report.getReferenceCode() + ".png"
        );

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                LanguageManager.get("details.pngImage"),
                "*.png"
            )
        );

        File file = fileChooser.showSaveDialog(stage);

        if (file == null) {
            return;
        }

        try {
            qrCodeService.saveQRCode(qrCodeImage, file);

            showMessage(
                "QR Code Saved",
                "The QR code was successfully saved."
            );

        } catch (IOException e) {
            e.printStackTrace();

            showMessage(
                "Save Failed",
                "Could not save the QR code: " + e.getMessage()
            );
        }
    }

    private void toggleFavorite(Button favoriteButton) {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                "Login Required",
                "Please log in to save favorite reports."
            );
            return;
        }

        favoriteButton.setDisable(true);

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() throws Exception {

                boolean alreadyFavorite = favoriteService.isFavorite(
                    report.getId(),
                    currentUser
                );

                if (alreadyFavorite) {
                    favoriteService.removeFavorite(
                        report.getId(),
                        currentUser
                    );
                    return false;
                }

                favoriteService.addFavorite(
                    report.getId(),
                    currentUser
                );
                return true;
            }
        };

        task.setOnSucceeded(event -> {

            updateFavoriteButton(
                favoriteButton,
                task.getValue()
            );

            favoriteButton.setDisable(false);
        });

        task.setOnFailed(event -> {

            favoriteButton.setDisable(false);

            Throwable error = task.getException();

            if (error != null) {
                error.printStackTrace();
            }

            showMessage(
                "Favorites",
                "Could not update this report's favorite status."
            );
        });

        Thread thread = new Thread(task, "favorite-toggle");
        thread.setDaemon(true);
        thread.start();
    }

    private void updateFavoriteButton(
        Button favoriteButton,
        boolean isFavorite
    ) {

        favoriteButton.setText(
            isFavorite
                ? LanguageManager.get("details.favoriteRemove")
                : LanguageManager.get("details.favoriteSave")
        );

        favoriteButton.setStyle(
            isFavorite
                ? "-fx-background-color: #FCEEEE;" +
                "-fx-text-fill: #B54747;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
                : "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
        );
    }

    private void loadReporterPrivacy() {

        User reporter = report.getReporter();

        if (reporter == null) {
            reporterNameValue.setText(tr("Unknown"));
            return;
        }

        User currentUser = AppSession.getCurrentUser();

        // Users can always see their own information.
        if (currentUser != null &&
                currentUser.getId() == reporter.getId()) {

            reporterNameValue.setText(reporter.getFullName());
            return;
        }

        // Administrators can access information for review purposes.
        if (AppSession.isAdmin()) {
            reporterNameValue.setText(reporter.getFullName());
            return;
        }

        Task<UserPreferences> task = new Task<>() {

            @Override
            protected UserPreferences call() throws Exception {

                return preferencesService.getPreferences(
                        reporter.getId()
                );
            }
        };

        task.setOnSucceeded(event -> {

            UserPreferences preferences = task.getValue();

            if (preferences.isPublicProfile()) {

                reporterNameValue.setText(reporter.getFullName());

            } else {

                reporterNameValue.setText(tr("Private User"));
            }
        });

        task.setOnFailed(event -> {

            // Fail closed: do not expose the name if privacy
            // preferences could not be retrieved.
            reporterNameValue.setText(tr("Private User"));

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task, "reporter-privacy-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        return label;
    }

    private HBox createInformationRow(
        String label1,
        String value1,
        String label2,
        String value2
    ) {

        VBox first = createInformationCell(label1, value1);
        VBox second = createInformationCell(label2, value2);

        HBox row = new HBox(25, first, second);

        HBox.setHgrow(first, Priority.ALWAYS);
        HBox.setHgrow(second, Priority.ALWAYS);

        return row;
    }

    private VBox createInformationCell(
        String labelText,
        String valueText
    ) {

        Label label = new Label(labelText);

        label.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        Label value = new Label(valueText);

        value.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        VBox cell = new VBox(5, label, value);

        return cell;
    }

    private void handleNavigation(String page) {

        switch (page) {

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

            case "Settings":
                SettingsScreen settingsScreen = new SettingsScreen(stage);
                stage.getScene().setRoot(settingsScreen.getView());
                break;

            case "Favorites":
                FavoritesScreen favorites = new FavoritesScreen(stage);
                stage.getScene().setRoot(favorites.getView());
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

            default:
                showMessage(
                    "Navigation",
                    page + " screen will be implemented soon."
                );
        }
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(tr(title));
        alert.setHeaderText(null);
        alert.setContentText(tr(message));
        alert.showAndWait();
    }

    private VBox createPhotoView() {

        VBox container = new VBox();

        container.setAlignment(Pos.CENTER);
        container.setPrefSize(300, 240);
        container.setMinSize(300, 240);
        container.setMaxSize(300, 240);

        container.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 10;"
        );

        ImageView imageView = new ImageView();

        imageView.setFitWidth(270);
        imageView.setFitHeight(210);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        container.getChildren().add(imageView);

        ImageLoader.load(imageView, report.getImagePath());

        return container;
    }

    private String safeText(String value) {
        return value == null || value.isBlank()
            ? tr("Not specified")
            : value;
    }

    private String formatStatus(ItemReport report) {

        if (report.getStatus() == null) {
            return tr("Unknown");
        }

        return switch (report.getStatus()) {
            case OPEN -> tr("Open");
            case MATCHED -> tr("Matched");
            case CLAIM_PENDING -> tr("Claim Pending");
            case RETURNED -> tr("Returned");
            case CLOSED -> tr("Closed");
        };
    }

    private void deleteReport() {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle(tr("Delete Report"));
        confirmation.setHeaderText(tr("Delete this report?"));
        confirmation.setContentText(
            tr("This action cannot be undone. Are you sure you want to continue?")
        );

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() throws Exception {
                return itemReportService.deleteReport(
                    report.getId(),
                    AppSession.getCurrentUser()
                );
            }
        };

        task.setOnSucceeded(event -> {

            if (Boolean.TRUE.equals(task.getValue())) {

                showMessage(
                    "Report Deleted",
                    "Your report was successfully deleted."
                );

                if (returnTo.equals("Found Items")) {
                    FoundItemsScreen screen = new FoundItemsScreen(stage);
                    stage.getScene().setRoot(screen.getView());
                } else {
                    LostItemsScreen screen = new LostItemsScreen(stage);
                    stage.getScene().setRoot(screen.getView());
                }

            } else {
                showMessage(
                    "Delete Failed",
                    "The report could not be deleted."
                );
            }
        });

        task.setOnFailed(event -> {

            Throwable error = task.getException();

            showMessage(
                "Delete Failed",
                error == null
                    ? "An unexpected error occurred."
                    : error.getMessage()
            );

            if (error != null) {
                error.printStackTrace();
            }
        });

        Thread thread = new Thread(task, "delete-report-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void applyTranslations(Parent parent) {

        for (javafx.scene.Node node : parent.getChildrenUnmodifiable()) {

            if (node instanceof Label label) {
                label.setText(tr(label.getText()));
            }

            if (node instanceof Button button) {
                button.setText(tr(button.getText()));
            }

            if (node instanceof Parent child) {
                applyTranslations(child);
            }
        }
    }

    private String tr(String text) {

        if (text == null) {
            return null;
        }

        if (text.startsWith("<  Back to ")) {
            String page = text.substring("<  Back to ".length());

            return LanguageManager.get("details.back") + " " +
                LanguageManager.get(
                    page.equals("Found Items")
                        ? "details.foundItems"
                        : "details.lostItems"
                );
        }

        if (text.startsWith("Could not save the QR code: ")) {
            return LanguageManager.get("details.qrSaveError") +
                text.substring("Could not save the QR code: ".length());
        }

        return switch (text) {
            case "Item Details" -> LanguageManager.get("details.title");
            case "View the complete information about this reported item." ->
                LanguageManager.get("details.subtitle");
            case "Uncategorized" -> LanguageManager.get("details.uncategorized");
            case "Description" -> LanguageManager.get("details.description");
            case "Item Information" -> LanguageManager.get("details.information");
            case "Date Found" -> LanguageManager.get("details.dateFound");
            case "Date Lost" -> LanguageManager.get("details.dateLost");
            case "Not specified" -> LanguageManager.get("details.notSpecified");
            case "Color" -> LanguageManager.get("details.color");
            case "Brand" -> LanguageManager.get("details.brand");
            case "Location" -> LanguageManager.get("details.location");
            case "Report Type" -> LanguageManager.get("details.reportType");
            case "Found Item" -> LanguageManager.get("details.foundItem");
            case "Lost Item" -> LanguageManager.get("details.lostItem");
            case "Reported By" -> LanguageManager.get("details.reportedBy");
            case "Loading..." -> LanguageManager.get("details.loading");
            case "Approximate Location" ->
                LanguageManager.get("details.approximateLocation");
            case "Distinguishing Features" ->
                LanguageManager.get("details.features");
            case "Report Reference & QR Code" ->
                LanguageManager.get("details.qrSection");
            case "Could not generate QR code." ->
                LanguageManager.get("details.qrError");
            case "Scan this QR code using your phone camera to view the report details." ->
                LanguageManager.get("details.qrExplanation");
            case "Save QR Code" -> LanguageManager.get("details.saveQR");
            case "Edit Report" -> LanguageManager.get("details.edit");
            case "Delete Report" -> LanguageManager.get("details.delete");
            case "Submit a Claim" -> LanguageManager.get("details.submitClaim");
            case "View Claims" -> LanguageManager.get("details.viewClaims");
            case "Report an Issue" -> LanguageManager.get("details.reportIssue");
            case "The reporting functionality will be implemented later." ->
                LanguageManager.get("details.reportIssueMessage");
            case "Unknown" -> LanguageManager.get("details.unknown");
            case "Private User" -> LanguageManager.get("details.privateUser");
            case "Open" -> LanguageManager.get("details.statusOpen");
            case "Matched" -> LanguageManager.get("details.statusMatched");
            case "Claim Pending" -> LanguageManager.get("details.statusClaimPending");
            case "Returned" -> LanguageManager.get("details.statusReturned");
            case "Closed" -> LanguageManager.get("details.statusClosed");
            case "Save Report QR Code" -> LanguageManager.get("details.saveQRTitle");
            case "PNG Image" -> LanguageManager.get("details.pngImage");
            case "QR Code Saved" -> LanguageManager.get("details.qrSaved");
            case "The QR code was successfully saved." ->
                LanguageManager.get("details.qrSavedMessage");
            case "Save Failed" -> LanguageManager.get("details.saveFailed");
            case "Could not save the QR code: " ->
                LanguageManager.get("details.qrSaveError");
            case "Delete this report?" ->
                LanguageManager.get("details.deleteConfirmationTitle");
            case "This action cannot be undone. Are you sure you want to continue?" ->
                LanguageManager.get("details.deleteConfirmationMessage");
            case "Report Deleted" -> LanguageManager.get("details.deleted");
            case "Your report was successfully deleted." ->
                LanguageManager.get("details.deletedMessage");
            case "Delete Failed" -> LanguageManager.get("details.deleteFailed");
            case "The report could not be deleted." ->
                LanguageManager.get("details.deleteError");
            case "An unexpected error occurred." ->
                LanguageManager.get("details.unexpectedError");
            case "Favorites" -> LanguageManager.get("details.favorites");
            case "Could not load the favorite status." ->
                LanguageManager.get("details.favoriteLoadError");
            case "Login Required" ->
                LanguageManager.get("details.favoriteLoginRequired");
            case "Please log in to save favorite reports." ->
                LanguageManager.get("details.favoriteLoginMessage");
            case "Could not update this report's favorite status." ->
                LanguageManager.get("details.favoriteUpdateError");
            case "Navigation" -> LanguageManager.get("details.navigation");
            default -> text.endsWith(" screen will be implemented soon.")
                ? LanguageManager.get("details.screenComingSoon")
                : text;
        };
    }

    public BorderPane getView() {
        return root;
    }
}
