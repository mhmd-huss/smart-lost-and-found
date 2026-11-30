
package com.smartlostfound.ui;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.Claim;
import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.ClaimStatus;
import com.smartlostfound.service.ClaimService;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FoundReportClaimsScreen {

    private final Stage stage;
    private final int reportId;
    private final String reportTitle;

    private final ClaimService claimService = new ClaimService();

    private BorderPane root;
    private FlowPane claimsContainer;

    private List<Claim> claims = new ArrayList<>();

    public FoundReportClaimsScreen(
            Stage stage,
            int reportId,
            String reportTitle) {

        this.stage = stage;
        this.reportId = reportId;
        this.reportTitle = reportTitle;

        createUI();
        loadClaims();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        Sidebar sidebar = new Sidebar(
                "Found Items",
                page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));

        Button backButton = new Button("←  Back to Found Items");

        backButton.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 9 14;" +
                "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> {

            FoundItemsScreen screen = new FoundItemsScreen(stage);

            stage.getScene().setRoot(screen.getView());
        });

        Label title = new Label("Claims for " + reportTitle);

        title.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
                "Review claims submitted by users for this found item."
        );

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;"
        );

        claimsContainer = new FlowPane();
        claimsContainer.setHgap(18);
        claimsContainer.setVgap(18);
        claimsContainer.setPrefWrapLength(850);

        content.getChildren().addAll(
                backButton,
                new VBox(7, title, subtitle),
                claimsContainer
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

    private void loadClaims() {

        claimsContainer.getChildren().clear();

        claimsContainer.getChildren().add(
                new Label("Loading claims...")
        );

        User currentUser = AppSession.getCurrentUser();

        Task<List<Claim>> task = new Task<>() {

            @Override
            protected List<Claim> call() throws Exception {

                return claimService.findByFoundReport(
                        reportId,
                        currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            claims = task.getValue();

            displayClaims();
        });

        task.setOnFailed(event -> {

            claimsContainer.getChildren().clear();

            showError(
                    "Could Not Load Claims",
                    getErrorMessage(task.getException())
            );
        });

        Thread thread = new Thread(task, "found-report-claims-loader");

        thread.setDaemon(true);
        thread.start();
    }

    private void displayClaims() {

        claimsContainer.getChildren().clear();

        if (claims.isEmpty()) {

            claimsContainer.getChildren().add(
                    new Label("No claims have been submitted for this item.")
            );

            return;
        }

        for (Claim claim : claims) {

            claimsContainer.getChildren().add(
                    createClaimCard(claim)
            );
        }
    }

    private VBox createClaimCard(Claim claim) {

        VBox card = new VBox(12);

        card.setPrefWidth(350);
        card.setPadding(new Insets(18));

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 10;"
        );

        String claimantName = claim.getClaimant() == null
                ? "Unknown user"
                : claim.getClaimant().getFullName();

        String submittedDate = claim.getSubmittedAt() == null
                ? "Unknown date"
                : claim.getSubmittedAt().format(
                        DateTimeFormatter.ofPattern("MMMM d, yyyy")
                );

        Label name = new Label(claimantName);

        name.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label date = new Label("Submitted: " + submittedDate);

        date.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;"
        );

        Label evidence = new Label(
                claim.getEvidenceDescription() == null
                        ? "No evidence description provided."
                        : claim.getEvidenceDescription()
        );

        evidence.setWrapText(true);

        evidence.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #64776C;"
        );

        String statusText = formatStatus(claim.getStatus());

        Label status = new Label(statusText);

        status.setStyle(getStatusStyle(claim.getStatus()));

        HBox bottom = new HBox(10);
        bottom.setAlignment(Pos.CENTER_RIGHT);

        Button messageButton = new Button("Open Conversation");

        messageButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 12;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;"
        );

        boolean approved = claim.getStatus() == ClaimStatus.APPROVED;

        messageButton.setVisible(approved);
        messageButton.setManaged(approved);

        messageButton.setOnAction(e -> {

            MessagingScreen screen = new MessagingScreen(
                    stage,
                    claim.getId()
            );

            stage.getScene().setRoot(screen.getView());
        });

        bottom.getChildren().addAll(status, messageButton);

        HBox.setHgrow(status, Priority.ALWAYS);

        card.getChildren().addAll(
                name,
                date,
                evidence,
                bottom
        );

        return card;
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

    private String getStatusStyle(ClaimStatus status) {

        String background;
        String foreground;

        switch (status) {

            case APPROVED, RETURNED -> {
                background = "#EAF1EC";
                foreground = "#245747";
            }

            case REJECTED -> {
                background = "#FCEBE8";
                foreground = "#A34C43";
            }

            case UNDER_REVIEW -> {
                background = "#FFF4DF";
                foreground = "#9B7130";
            }

            default -> {
                background = "#F5F3EC";
                foreground = "#64776C";
            }
        }

        return
                "-fx-background-color: " + background + ";" +
                "-fx-text-fill: " + foreground + ";" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 5 9;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;";
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Found Items":
                FoundItemsScreen found = new FoundItemsScreen(stage);
                stage.getScene().setRoot(found.getView());
                break;

            case "Claims":
                ClaimsScreen claimsScreen = new ClaimsScreen(stage);
                stage.getScene().setRoot(claimsScreen.getView());
                break;

            case "Dashboard":
                DashboardScreen dashboard = new DashboardScreen(stage);
                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lost = new LostItemsScreen(stage);
                stage.getScene().setRoot(lost.getView());
                break;

            case "Logout":
                AppSession.logout();
                LoginScreen login = new LoginScreen(stage);
                stage.getScene().setRoot(login.getView());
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
        }
    }

    private String getErrorMessage(Throwable error) {

        return error == null || error.getMessage() == null
                ? "An unexpected error occurred."
                : error.getMessage();
    }

    private void showError(String title, String message) {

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
