
package com.smartlostfound.ui;

import java.io.File;
import java.util.List;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.service.ClaimService;
import com.smartlostfound.util.KeyboardNavigation;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class ClaimSubmissionScreen {

    private final Stage stage;
    private final ItemReport report;
    private final String returnTo;

    private final ClaimService claimService = new ClaimService();

    private BorderPane root;

    private TextArea evidenceArea;
    private Label fileLabel;
    private Label messageLabel;
    private Button submitButton;

    private String evidenceFilePath;

    public ClaimSubmissionScreen(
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

        Sidebar sidebar = new Sidebar(
            "Claims",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Back button
        Button backButton = new Button("<  Back to Item Details");

        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 12px;" +
            "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> goBack());

        // Header
        Label title = new Label("Submit a Claim");

        title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Provide information that helps verify your ownership of this item."
        );

        subtitle.setWrapText(true);

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Item information card
        VBox itemCard = new VBox(10);
        itemCard.setPadding(new Insets(20));

        itemCard.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-background-radius: 10;"
        );

        Label itemTitle = new Label(report.getTitle());

        itemTitle.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        String category = report.getCategory() == null
            ? "Uncategorized"
            : report.getCategory().getName();

        Label itemInformation = new Label(
            "Category: " + category +
            "    |    Location: " +
            (report.getLocation() == null
                ? "Not specified"
                : report.getLocation())
        );

        itemInformation.setWrapText(true);

        itemInformation.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #64776C;"
        );

        itemCard.getChildren().addAll(
            itemTitle,
            itemInformation
        );

        // Evidence section
        VBox formCard = new VBox(16);
        formCard.setPadding(new Insets(25));

        formCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 12;"
        );

        Label evidenceTitle = new Label("Ownership Evidence");

        evidenceTitle.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label evidenceDescription = new Label(
            "Explain how you can prove that this item belongs to you. " +
            "For example, describe unique marks, contents, or details " +
            "that are not mentioned in the public report."
        );

        evidenceDescription.setWrapText(true);

        evidenceDescription.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        evidenceArea = new TextArea();

        evidenceArea.setPromptText(
            "Describe the evidence that proves your ownership..."
        );

        evidenceArea.setWrapText(true);
        evidenceArea.setPrefRowCount(6);

        evidenceArea.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-background-radius: 7;"
        );

        // Optional evidence attachment
        Label attachmentTitle = new Label(
            "Supporting File (Optional)"
        );

        attachmentTitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        Button chooseFileButton = new Button("Choose File");

        chooseFileButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        fileLabel = new Label("No file selected");

        fileLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        chooseFileButton.setOnAction(e -> chooseEvidenceFile());

        HBox attachmentRow = new HBox(
            12,
            chooseFileButton,
            fileLabel
        );

        attachmentRow.setAlignment(Pos.CENTER_LEFT);

        messageLabel = new Label();
        messageLabel.setWrapText(true);

        messageLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #B94A48;"
        );

        formCard.getChildren().addAll(
            evidenceTitle,
            evidenceDescription,
            evidenceArea,
            attachmentTitle,
            attachmentRow,
            messageLabel
        );

        // Action buttons
        Button cancelButton = new Button("Cancel");

        cancelButton.setPrefSize(110, 42);

        cancelButton.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-text-fill: #64776C;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        cancelButton.setOnAction(e -> goBack());

        submitButton = new Button("Submit Claim");

        submitButton.setPrefSize(140, 42);

        submitButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        submitButton.setOnAction(e -> submitClaim());

        HBox actions = new HBox(
            12,
            cancelButton,
            submitButton
        );

        actions.setAlignment(Pos.CENTER_RIGHT);

        content.getChildren().addAll(
            backButton,
            header,
            itemCard,
            formCard,
            actions
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );
    }

    private void chooseEvidenceFile() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Select Supporting Evidence");

        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter(
                "Images",
                "*.png", "*.jpg", "*.jpeg"
            ),
            new FileChooser.ExtensionFilter(
                "PDF Documents",
                "*.pdf"
            ),
            new FileChooser.ExtensionFilter(
                "All Files",
                "*.*"
            )
        );

        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {

            evidenceFilePath = selectedFile.getAbsolutePath();

            fileLabel.setText(selectedFile.getName());
            fileLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #245747;"
            );
        }
    }

    private void submitClaim() {

        String evidence = evidenceArea.getText().trim();

        if (evidence.length() < 10) {

            messageLabel.setText(
                "Please provide at least 10 characters describing your evidence."
            );

            return;
        }

        if (AppSession.getCurrentUser() == null) {

            showMessage(
                "Authentication Error",
                "You must be logged in to submit a claim."
            );

            return;
        }

        messageLabel.setText("");

        submitButton.setDisable(true);
        submitButton.setText("Submitting...");

        Task<Void> task = new Task<>() {

            @Override
            protected Void call() throws Exception {

                claimService.submitClaim(
                    report.getId(),
                    evidence,
                    evidenceFilePath,
                    AppSession.getCurrentUser()
                );

                return null;
            }
        };

        task.setOnSucceeded(e -> {

            showMessage(
                "Claim Submitted",
                "Your claim has been submitted successfully. " +
                "You can follow its progress from the Claims page."
            );

            ClaimsScreen claimsScreen = new ClaimsScreen(stage);

            stage.getScene().setRoot(
                claimsScreen.getView()
            );
        });

        task.setOnFailed(e -> {

            submitButton.setDisable(false);
            submitButton.setText("Submit Claim");

            Throwable exception = task.getException();

            messageLabel.setText(
                exception == null
                    ? "Something went wrong while submitting your claim."
                    : exception.getMessage()
            );
        });

        Thread thread = new Thread(task);

        thread.setDaemon(true);
        thread.start();
    }

    private void goBack() {

        ItemDetailsScreen detailsScreen =
            new ItemDetailsScreen(stage, report, returnTo);

        stage.getScene().setRoot(detailsScreen.getView());
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Dashboard":
                stage.getScene().setRoot(
                    new DashboardScreen(stage).getView()
                );
                break;

            case "Lost Items":
                stage.getScene().setRoot(
                    new LostItemsScreen(stage).getView()
                );
                break;

            case "Found Items":
                stage.getScene().setRoot(
                    new FoundItemsScreen(stage).getView()
                );
                break;

            case "Report Item":
                stage.getScene().setRoot(
                    new ReportItemScreen(stage).getView()
                );
                break;

            case "Claims":
                stage.getScene().setRoot(
                    new ClaimsScreen(stage).getView()
                );
                break;

            case "Notifications":
                stage.getScene().setRoot(
                    new NotificationsScreen(stage).getView()
                );
                break;

            case "Profile":
                stage.getScene().setRoot(
                    new ProfileScreen(stage).getView()
                );
                break;

            case "Settings":
                stage.getScene().setRoot(
                    new SettingsScreen(stage).getView()
                );
                break;

            case "Logout":
                AppSession.logout();

                stage.getScene().setRoot(
                    new LoginScreen(stage).getView()
                );
                break;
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
