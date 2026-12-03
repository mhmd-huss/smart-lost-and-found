
package com.smartlostfound.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.List;
import com.smartlostfound.util.KeyboardNavigation;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.app.MainApp;
import com.smartlostfound.model.User;
import com.smartlostfound.service.AuthenticationService;

import java.sql.SQLException;
import java.util.Optional;
import com.smartlostfound.service.UserPreferencesService;
import com.smartlostfound.model.UserPreferences;
import com.smartlostfound.util.LanguageManager;
import javafx.geometry.NodeOrientation;
import com.smartlostfound.util.AppDialog;
import javafx.concurrent.Task;

public class LoginScreen {

    private Stage stage;
    private StackPane root;

    private TextField usernameField;
    private PasswordField passwordField;
    private TextField visiblePasswordField;
    private CheckBox showPasswordCheckBox;
    private Button loginButton;
    private StackPane loadingOverlay;

    private final AuthenticationService authenticationService =
        new AuthenticationService();

    public LoginScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    
    private void createUI() {

        stage.setMaximized(true);

        boolean arabic = LanguageManager.isArabic();

        NodeOrientation orientation = arabic
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT;

        // Root
        root = new StackPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Main container - keep its left/right panel arrangement
        HBox mainContainer = new HBox();
        mainContainer.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
        mainContainer.setMaxSize(1000, 570);
        mainContainer.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(24,61,50,0.13), 25, 0.15, 0, 8);"
        );

        // Left branding section
        VBox brandingSection = new VBox(22);
        brandingSection.setNodeOrientation(orientation);
        brandingSection.setPrefWidth(430);
        brandingSection.setPadding(new Insets(45));
        brandingSection.setAlignment(
            arabic ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
        );
        brandingSection.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-background-radius: 18 0 0 18;"
        );

        Label logo = new Label(LanguageManager.get("login.logo"));
        logo.setTextFill(Color.web("#D6AA57"));
        logo.setFont(Font.font("Segoe UI", 16));
        logo.setStyle("-fx-font-weight: bold; -fx-letter-spacing: 2;");

        Region spacer1 = new Region();
        VBox.setVgrow(spacer1, Priority.ALWAYS);

        Label heading1 = new Label(LanguageManager.get("login.heading1"));
        heading1.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label heading2 = new Label(LanguageManager.get("login.heading2"));
        heading2.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label description = new Label(
            LanguageManager.get("login.description")
        );
        description.setWrapText(true);
        description.setStyle(
            "-fx-text-fill: #D5E0D9;" +
            "-fx-font-size: 14px;" +
            "-fx-line-spacing: 5px;"
        );

        Region spacer2 = new Region();
        VBox.setVgrow(spacer2, Priority.ALWAYS);

        Label footer = new Label(LanguageManager.get("login.footer"));
        footer.setStyle(
            "-fx-text-fill: #D6AA57;" +
            "-fx-font-size: 13px;" +
            "-fx-font-style: italic;"
        );

        brandingSection.getChildren().addAll(
            logo,
            spacer1,
            heading1,
            heading2,
            description,
            spacer2,
            footer
        );

        // Right login section
        VBox loginSection = new VBox(18);
        loginSection.setNodeOrientation(orientation);
        loginSection.setPrefWidth(570);
        loginSection.setPadding(new Insets(55, 65, 55, 65));
        loginSection.setAlignment(Pos.CENTER);
        loginSection.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 0 18 18 0;"
        );

        // Welcome text
        VBox welcomeSection = new VBox(8);
        welcomeSection.setNodeOrientation(orientation);
        welcomeSection.setAlignment(
            arabic ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
        );

        Label welcomeLabel = new Label(
            LanguageManager.get("login.welcome")
        );
        welcomeLabel.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            LanguageManager.get("login.subtitle")
        );
        subtitle.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;"
        );

        welcomeSection.getChildren().addAll(
            welcomeLabel,
            subtitle
        );

        // Username
        VBox usernameBox = new VBox(8);
        usernameBox.setNodeOrientation(orientation);

        Label usernameLabel = new Label(
            LanguageManager.get("login.username")
        );
        usernameLabel.setStyle(
            "-fx-text-fill: #29483C;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        usernameField = new TextField();
        usernameField.setPromptText(
            LanguageManager.get("login.username.prompt")
        );
        usernameField.setPrefHeight(46);
        usernameField.setMaxWidth(Double.MAX_VALUE);
        styleInput(usernameField);

        usernameBox.getChildren().addAll(
            usernameLabel,
            usernameField
        );

        // Password
        VBox passwordBox = new VBox(8);
        passwordBox.setNodeOrientation(orientation);

        Label passwordLabel = new Label(
            LanguageManager.get("login.password")
        );
        passwordLabel.setStyle(
            "-fx-text-fill: #29483C;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        passwordField = new PasswordField();
        passwordField.setPromptText(
            LanguageManager.get("login.password.prompt")
        );
        passwordField.setPrefHeight(46);
        styleInput(passwordField);

        visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText(
            LanguageManager.get("login.password.prompt")
        );
        visiblePasswordField.setPrefHeight(46);
        styleInput(visiblePasswordField);

        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        // Synchronize both password fields
        passwordField.textProperty().bindBidirectional(
            visiblePasswordField.textProperty()
        );

        showPasswordCheckBox = new CheckBox(
            LanguageManager.get("login.showPassword")
        );

        // Show / hide password
        showPasswordCheckBox.setOnAction(e -> {

            boolean show = showPasswordCheckBox.isSelected();

            passwordField.setVisible(!show);
            passwordField.setManaged(!show);

            visiblePasswordField.setVisible(show);
            visiblePasswordField.setManaged(show);
        });

        passwordBox.getChildren().addAll(
            passwordLabel,
            passwordField,
            visiblePasswordField,
            showPasswordCheckBox
        );

        // Login button
        loginButton = new Button(
            LanguageManager.get("login.signIn")
        );
        loginButton.setDefaultButton(true);
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(48);

        loginButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-background-radius: 8;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        loginButton.setOnMouseEntered(e ->
            loginButton.setStyle(
                "-fx-background-color: #245747;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
            )
        );

        loginButton.setOnMouseExited(e ->
            loginButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
            )
        );

        loginButton.setOnAction(e -> handleLogin());

        // Registration link
        HBox registerSection = new HBox(5);
        registerSection.setNodeOrientation(orientation);
        registerSection.setAlignment(Pos.CENTER);

        Label registerText = new Label(
            LanguageManager.get("login.noAccount")
        );
        registerText.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;"
        );

        Hyperlink registerLink = new Hyperlink(
            LanguageManager.get("login.register")
        );
        registerLink.setStyle(
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        registerLink.setOnAction(e ->
            stage.getScene().setRoot(new RegisterScreen(stage).getView())
        );

        registerSection.getChildren().addAll(
            registerText,
            registerLink
        );

        // Assemble login section
        loginSection.getChildren().addAll(
            welcomeSection,
            usernameBox,
            passwordBox,
            loginButton,
            registerSection
        );

        HBox.setHgrow(loginSection, Priority.ALWAYS);

        // Assemble main container
        mainContainer.getChildren().addAll(
            brandingSection,
            loginSection
        );

        root.getChildren().add(mainContainer);

        loadingOverlay = createLoadingOverlay();
        root.getChildren().add(loadingOverlay);

        // Preserve keyboard navigation
        KeyboardNavigation.enable(root, List.of(
            usernameField,
            passwordField,
            visiblePasswordField,
            showPasswordCheckBox,
            loginButton,
            registerLink
        ));
    }


    private void styleInput(TextField field) {

        field.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #E2E7E1;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1px;" +
            "-fx-padding: 0 14px;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #183D32;"
        );
    }

    
    private void handleLogin() {

        if (loginButton.isDisabled()) {
            return;
        }

        String usernameOrEmail = usernameField.getText().trim();
        String password = passwordField.getText();

        loginButton.setDisable(true);

        loadingOverlay.setManaged(true);
        loadingOverlay.setVisible(true);

        Task<LoginResult> task = new Task<>() {

            @Override
            protected LoginResult call() throws Exception {

                Optional<User> result = authenticationService.login(
                    usernameOrEmail,
                    password
                );

                if (result.isEmpty()) {
                    return null;
                }

                User user = result.get();

                UserPreferencesService preferencesService =
                    new UserPreferencesService();

                UserPreferences preferences =
                    preferencesService.getPreferences(user.getId());

                return new LoginResult(user, preferences);
            }
        };

        task.setOnSucceeded(e -> {

            loadingOverlay.setVisible(false);
            loadingOverlay.setManaged(false);
            loginButton.setDisable(false);

            LoginResult result = task.getValue();

            if (result == null) {

                showAlert(
                    Alert.AlertType.ERROR,
                    LanguageManager.get("login.failed"),
                    LanguageManager.get("login.incorrectCredentials")
                );

                return;
            }

            AppSession.setCurrentUser(result.user);

            LanguageManager.setLanguage(
                result.preferences.getLanguage()
            );

            MainApp.saveLastUsedLanguage(
                LanguageManager.getCurrentLanguage()
            );

            DashboardScreen dashboard = new DashboardScreen(stage);
            stage.getScene().setRoot(dashboard.getView());
        });

        task.setOnFailed(e -> {

            loadingOverlay.setVisible(false);
            loadingOverlay.setManaged(false);
            loginButton.setDisable(false);

            Throwable error = task.getException();

            if (error instanceof IllegalArgumentException) {

                showAlert(
                    Alert.AlertType.ERROR,
                    LanguageManager.get("login.failed"),
                    error.getMessage()
                );

            } else {

                showAlert(
                    Alert.AlertType.ERROR,
                    LanguageManager.get("login.databaseError"),
                    LanguageManager.get("login.databaseError.message")
                );

                if (error != null) {
                    error.printStackTrace();
                }
            }
        });

        Thread thread = new Thread(task, "login-task");
        thread.setDaemon(true);
        thread.start();
    }


    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {
        if (type == Alert.AlertType.ERROR) {
            AppDialog.showError(title, message);
        } else if (type == Alert.AlertType.WARNING) {
            AppDialog.showWarning(title, message);
        } else {
            AppDialog.showInfo(title, message);
        }
    }

    private StackPane createLoadingOverlay() {

        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(48, 48);
        spinner.setMaxSize(48, 48);
        spinner.setStyle("-fx-progress-color: #245747;");

        Label loadingText = new Label(
            LanguageManager.get("login.signIn") + "..."
        );

        loadingText.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        VBox loadingCard = new VBox(16, spinner, loadingText);
        loadingCard.setAlignment(Pos.CENTER);
        loadingCard.setPadding(new Insets(30, 45, 30, 45));

        loadingCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 14;" +
            "-fx-effect: dropshadow(gaussian, rgba(24,61,50,0.15), 20, 0.1, 0, 5);"
        );

        StackPane overlay = new StackPane(loadingCard);

        overlay.setStyle(
            "-fx-background-color: rgba(24,61,50,0.25);"
        );

        overlay.setAlignment(Pos.CENTER);
        overlay.setPickOnBounds(true);

        overlay.setVisible(false);
        overlay.setManaged(false);

        return overlay;
    }

    public Parent getView() {
        return root;
    }

    private static class LoginResult {

        private final User user;
        private final UserPreferences preferences;

        private LoginResult(
                User user,
                UserPreferences preferences) {

            this.user = user;
            this.preferences = preferences;
        }
    }
}
