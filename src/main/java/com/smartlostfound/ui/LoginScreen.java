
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
import com.smartlostfound.model.User;
import com.smartlostfound.service.AuthenticationService;

import java.sql.SQLException;
import java.util.Optional;

public class LoginScreen {

    private Stage stage;
    private StackPane root;

    private TextField usernameField;
    private PasswordField passwordField;
    private TextField visiblePasswordField;
    private CheckBox showPasswordCheckBox;

    private final AuthenticationService authenticationService =
        new AuthenticationService();

    public LoginScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        stage.setMaximized(true);

        // Root
        root = new StackPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Main container
        HBox mainContainer = new HBox();
        mainContainer.setMaxSize(1000, 570);
        mainContainer.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 18;" +
            "-fx-effect: dropshadow(gaussian, rgba(24,61,50,0.13), 25, 0.15, 0, 8);"
        );

        // Left branding section
        VBox brandingSection = new VBox(22);
        brandingSection.setPrefWidth(430);
        brandingSection.setPadding(new Insets(45));
        brandingSection.setAlignment(Pos.CENTER_LEFT);
        brandingSection.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-background-radius: 18 0 0 18;"
        );

        Label logo = new Label("SMART LOST & FOUND");
        logo.setTextFill(Color.web("#D6AA57"));
        logo.setFont(Font.font("Segoe UI", 16));
        logo.setStyle("-fx-font-weight: bold; -fx-letter-spacing: 2;");

        Region spacer1 = new Region();
        VBox.setVgrow(spacer1, Priority.ALWAYS);

        Label heading1 = new Label("Lost something?");
        heading1.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label heading2 = new Label("Find it again.");
        heading2.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label description = new Label(
            "A smarter way to reconnect people with their belongings."
        );
        description.setWrapText(true);
        description.setStyle(
            "-fx-text-fill: #D5E0D9;" +
            "-fx-font-size: 14px;" +
            "-fx-line-spacing: 5px;"
        );

        Region spacer2 = new Region();
        VBox.setVgrow(spacer2, Priority.ALWAYS);

        Label footer = new Label("Every item has a way home.");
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
        loginSection.setPrefWidth(570);
        loginSection.setPadding(new Insets(55, 65, 55, 65));
        loginSection.setAlignment(Pos.CENTER);
        loginSection.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 0 18 18 0;"
        );

        // Welcome text
        VBox welcomeSection = new VBox(8);

        Label welcomeLabel = new Label("Welcome back");
        welcomeLabel.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 30px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Sign in to your account to continue."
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

        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle(
            "-fx-text-fill: #29483C;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(46);
        usernameField.setMaxWidth(Double.MAX_VALUE);
        styleInput(usernameField);

        usernameBox.getChildren().addAll(
            usernameLabel,
            usernameField
        );

        // Password
        VBox passwordBox = new VBox(8);

        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle(
            "-fx-text-fill: #29483C;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(46);
        styleInput(passwordField);

        visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("Enter your password");
        visiblePasswordField.setPrefHeight(46);
        styleInput(visiblePasswordField);

        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        // Synchronize both password fields
        passwordField.textProperty().bindBidirectional(
            visiblePasswordField.textProperty()
        );

        showPasswordCheckBox = new CheckBox("Show password");
        // showPasswordCheckBox.setStyle(
        //     "-fx-text-fill: #64776C;" +
        //     "-fx-font-size: 12px;" +
        //     "-fx-font-family: 'Segoe UI';" +
        //     "-fx-cursor: hand;"
        // );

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
        Button loginButton = new Button("Sign In");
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
        registerSection.setAlignment(Pos.CENTER);

        Label registerText = new Label(
            "Don't have an account?"
        );
        registerText.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;"
        );

        Hyperlink registerLink = new Hyperlink("Register");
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

        String usernameOrEmail = usernameField.getText().trim();
        String password = passwordField.getText();

        try {

            Optional<User> result = authenticationService.login(
                    usernameOrEmail,
                    password
            );

            if (result.isEmpty()) {
                showAlert(
                        Alert.AlertType.ERROR,
                        "Login Failed",
                        "Incorrect username/email or password."
                );
                return;
            }

            User user = result.get();

            AppSession.setCurrentUser(user);

            DashboardScreen dashboard = new DashboardScreen(stage);
            stage.getScene().setRoot(dashboard.getView());

        }catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Login Failed",
                    e.getMessage()
            );
        }catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not connect to the database. Please try again."
            );

            e.printStackTrace();
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message
    ) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public Parent getView() {
        return root;
    }
}
