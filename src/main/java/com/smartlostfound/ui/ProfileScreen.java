
package com.smartlostfound.ui;

import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.User;
import com.smartlostfound.service.UserService;

import javafx.concurrent.Task;

public class ProfileScreen {

    private Stage stage;
    private BorderPane root;

    private TextField nameField;
    private TextField usernameField;
    private TextField emailField;

    private PasswordField currentPasswordField;
    private PasswordField newPasswordField;
    private PasswordField confirmPasswordField;

    private boolean editing = false;

    private Button editButton;
    private Button saveButton;
    private Button cancelButton;

    private final UserService userService = new UserService();

    private Label avatarLabel;
    private Label displayNameLabel;
    private Label accountRoleLabel;
    private Label roleValueLabel;
    private Label dateValueLabel;

    private String originalFullName;
    private String originalEmail;

    public ProfileScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Profile",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label("My Profile");
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Manage your personal information and account settings."
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Profile information card
        VBox profileCard = new VBox(22);
        profileCard.setPadding(new Insets(25));
        profileCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 12;"
        );

        // Avatar and user information
        avatarLabel = new Label("?");
        avatarLabel.setMinSize(65, 65);
        avatarLabel.setMaxSize(65, 65);
        avatarLabel.setAlignment(Pos.CENTER);
        avatarLabel.setStyle(
            "-fx-background-color: #D6AA57;" +
            "-fx-background-radius: 50%;" +
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );

        displayNameLabel = new Label("Loading...");
        displayNameLabel.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        accountRoleLabel = new Label("Loading account...");
        accountRoleLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox userInfo = new VBox(6, displayNameLabel, accountRoleLabel);

        HBox userHeader = new HBox(18, avatarLabel, userInfo);
        userHeader.setAlignment(Pos.CENTER_LEFT);

        // Personal information
        Label personalTitle = createSectionTitle(
            "Personal Information"
        );

        nameField = createTextField("Mohamad Mahdi");
        usernameField = createTextField("mhmd-huss");
        emailField = createTextField("student@example.com");

        nameField.setEditable(false);
        usernameField.setEditable(false);
        emailField.setEditable(false);

        VBox personalFields = new VBox(
            16,
            createFormField("Full Name", nameField),
            createFormField("Username", usernameField),
            createFormField("Email Address", emailField)
        );

        // Account information
        Label accountTitle = createSectionTitle(
            "Account Information"
        );

        roleValueLabel = createInfoLabel("Loading...");
        dateValueLabel = createInfoLabel("Loading...");

        HBox accountInformation = new HBox(
            40,
            createInformationCell("Account Role", roleValueLabel),
            createInformationCell("Member Since", dateValueLabel)
        );

        editButton = createButton("Edit Profile", "#183D32", "white");
        saveButton = createButton("Save Changes", "#245747", "white");
        cancelButton = createButton("Cancel", "#F5F3EC", "#64776C");

        saveButton.setVisible(false);
        saveButton.setManaged(false);

        cancelButton.setVisible(false);
        cancelButton.setManaged(false);

        HBox actionButtons = new HBox(
            10,
            editButton,
            cancelButton,
            saveButton
        );

        actionButtons.setAlignment(Pos.CENTER_RIGHT);

        editButton.setOnAction(e -> {

            originalFullName = nameField.getText();
            originalEmail = emailField.getText();

            editing = true;

            nameField.setEditable(true);
            emailField.setEditable(true);

            editButton.setVisible(false);
            editButton.setManaged(false);

            saveButton.setVisible(true);
            saveButton.setManaged(true);

            cancelButton.setVisible(true);
            cancelButton.setManaged(true);
        });

        cancelButton.setOnAction(e -> {

            nameField.setText(originalFullName);
            emailField.setText(originalEmail);

            setEditing(false);
        });

        saveButton.setOnAction(e -> saveProfile());

        profileCard.getChildren().addAll(
            userHeader,
            personalTitle,
            personalFields,
            accountTitle,
            accountInformation,
            actionButtons
        );

        // Change password card
        VBox passwordCard = new VBox(18);
        passwordCard.setPadding(new Insets(25));
        passwordCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 12;"
        );

        Label passwordTitle = createSectionTitle(
            "Change Password"
        );

        Label passwordDescription = new Label(
            "Update your password to keep your account secure."
        );

        passwordDescription.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #78877F;"
        );

        currentPasswordField = createPasswordField(
            "Current Password"
        );

        newPasswordField = createPasswordField(
            "New Password"
        );

        confirmPasswordField = createPasswordField(
            "Confirm New Password"
        );

        VBox passwordFields = new VBox(
            14,
            createFormField("Current Password", currentPasswordField),
            createFormField("New Password", newPasswordField),
            createFormField("Confirm New Password", confirmPasswordField)
        );

        Button changePasswordButton = createButton(
            "Update Password",
            "#183D32",
            "white"
        );

        changePasswordButton.setOnAction(e -> changePassword());

        passwordCard.getChildren().addAll(
            passwordTitle,
            passwordDescription,
            passwordFields,
            changePasswordButton
        );

        content.getChildren().addAll(
            header,
            profileCard,
            passwordCard
        );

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

        loadProfileData();
    }

    private TextField createTextField(String value) {

        TextField field = new TextField(value);
        field.setPrefHeight(42);

        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 6;" +
            "-fx-padding: 0 12px;" +
            "-fx-font-size: 12px;"
        );

        return field;
    }

    private PasswordField createPasswordField(String prompt) {

        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setPrefHeight(42);

        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 6;" +
            "-fx-padding: 0 12px;" +
            "-fx-font-size: 12px;"
        );

        return field;
    }

    private VBox createFormField(String labelText, javafx.scene.Node field) {

        Label label = new Label(labelText);
        label.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        return new VBox(8, label, field);
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        return label;
    }

    private Label createInfoLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        return label;
    }

    private VBox createInformationCell(
        String title,
        Label value
    ) {

        Label heading = new Label(title);

        heading.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        return new VBox(6, heading, value);
    }

    private Button createButton(
        String text,
        String background,
        String foreground
    ) {

        Button button = new Button(text);
        button.setPrefHeight(40);

        button.setStyle(
            "-fx-background-color: " + background + ";" +
            "-fx-text-fill: " + foreground + ";" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 0 16px;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        return button;
    }

    private void setEditing(boolean value) {

        editing = value;

        nameField.setEditable(value);
        emailField.setEditable(value);

        editButton.setVisible(!value);
        editButton.setManaged(!value);

        saveButton.setVisible(value);
        saveButton.setManaged(value);

        cancelButton.setVisible(value);
        cancelButton.setManaged(value);
    }
    private void saveProfile() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        String fullName = nameField.getText();
        String email = emailField.getText();

        Task<User> task = new Task<>() {

            @Override
            protected User call() throws Exception {

                return userService.updateProfile(
                        currentUser,
                        fullName,
                        email
                );
            }
        };

        task.setOnSucceeded(e -> {

            User updatedUser = task.getValue();

            // Update session
            AppSession.setCurrentUser(updatedUser);

            // Update displayed information
            displayNameLabel.setText(updatedUser.getFullName());
            emailField.setText(updatedUser.getEmail());
            nameField.setText(updatedUser.getFullName());

            avatarLabel.setText(
                    getInitials(updatedUser.getFullName())
            );

            setEditing(false);

            showMessage(
                    "Profile Updated",
                    "Your profile information has been updated successfully."
            );
        });

        task.setOnFailed(e -> {

            Throwable error = task.getException();

            showMessage(
                    "Update Failed",
                    error != null
                            ? error.getMessage()
                            : "Could not update your profile."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void changePassword() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        String current = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() throws Exception {

                return userService.changePassword(
                        currentUser,
                        current,
                        newPassword,
                        confirm
                );
            }
        };

        task.setOnSucceeded(e -> {

            if (Boolean.TRUE.equals(task.getValue())) {

                showMessage(
                        "Password Updated",
                        "Your password has been changed successfully."
                );

                currentPasswordField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();

            } else {

                showMessage(
                        "Update Failed",
                        "Could not update your password."
                );
            }
        });

        task.setOnFailed(e -> {

            Throwable error = task.getException();

            showMessage(
                    "Password Update Failed",
                    error != null
                            ? error.getMessage()
                            : "Could not change your password."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Profile":
                ProfileScreen profileScreen = new ProfileScreen(stage);
                stage.getScene().setRoot(profileScreen.getView());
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
                ReportItemScreen reportScreen = new ReportItemScreen(stage);
                stage.getScene().setRoot(reportScreen.getView());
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

            case "Logout":
                LoginScreen loginScreen = new LoginScreen(stage);
                stage.getScene().setRoot(loginScreen.getView());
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

    private void loadProfileData() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage("Session Error", "Please log in again.");
            return;
        }

        Task<User> task = new Task<>() {

            @Override
            protected User call() throws Exception {

                return userService.getProfile(currentUser)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "User account not found."
                                )
                        );
            }
        };

        task.setOnSucceeded(e -> {

            User user = task.getValue();

            // Personal information
            nameField.setText(user.getFullName());
            usernameField.setText(user.getUsername());
            emailField.setText(user.getEmail());

            // Header
            displayNameLabel.setText(user.getFullName());
            accountRoleLabel.setText(
                    getRoleDisplayName(user) + " Account"
            );

            avatarLabel.setText(getInitials(user.getFullName()));

            // Account information
            roleValueLabel.setText(getRoleDisplayName(user));

            if (user.getCreatedAt() != null) {
                dateValueLabel.setText(
                        user.getCreatedAt().format(
                                DateTimeFormatter.ofPattern("MMMM yyyy")
                        )
                );
            } else {
                dateValueLabel.setText("Unknown");
            }

            // Keep the session information updated
            AppSession.setCurrentUser(user);
        });

        task.setOnFailed(e -> {

            Throwable error = task.getException();

            showMessage(
                    "Profile Error",
                    error != null
                            ? error.getMessage()
                            : "Could not load your profile."
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private String getRoleDisplayName(User user) {

        if (user.getRole() == null) {
            return "User";
        }

        return user.getRole().name().equals("ADMIN")
                ? "Administrator"
                : "Student";
    }

    private String getInitials(String fullName) {

        if (fullName == null || fullName.isBlank()) {
            return "?";
        }

        String[] parts = fullName.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (
                parts[0].substring(0, 1) +
                parts[parts.length - 1].substring(0, 1)
        ).toUpperCase();
    }
}
