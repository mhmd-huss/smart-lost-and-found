
package com.smartlostfound.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.List;
import com.smartlostfound.util.KeyboardNavigation;
import com.smartlostfound.service.AuthenticationService;

import java.sql.SQLException;

public class RegisterScreen {

    private Stage stage;
    private StackPane root;

    private TextField fullNameField;
    private TextField usernameField;
    private TextField emailField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;

    private final AuthenticationService authenticationService =
        new AuthenticationService();

    public RegisterScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        root = new StackPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Main horizontal card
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
        logo.setStyle("-fx-font-weight: bold;");

        Region spacer1 = new Region();
        VBox.setVgrow(spacer1, Priority.ALWAYS);

        Label heading1 = new Label("Join our");
        heading1.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label heading2 = new Label("community.");

        heading2.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label description = new Label(
            "Create an account and help people reconnect with their belongings."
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

        // Right registration section
        VBox registerSection = new VBox(13);

        registerSection.setPrefWidth(570);
        registerSection.setPadding(new Insets(35, 60, 35, 60));
        registerSection.setAlignment(Pos.CENTER);

        registerSection.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 0 18 18 0;"
        );

        // Heading
        VBox welcomeSection = new VBox(7);

        Label welcomeLabel = new Label("Create an account");

        welcomeLabel.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Enter your details to get started."
        );

        subtitle.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;"
        );

        welcomeSection.getChildren().addAll(
            welcomeLabel,
            subtitle
        );

        // Input fields
        fullNameField = createField("Enter your full name");
        usernameField = createField("Choose a username");
        emailField = createField("Enter your email address");

        passwordField = new PasswordField();
        passwordField.setPromptText("Create a password");
        passwordField.setPrefHeight(42);
        styleInput(passwordField);

        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your password");
        confirmPasswordField.setPrefHeight(42);
        styleInput(confirmPasswordField);

        // Form
        VBox form = new VBox(10);

        form.getChildren().addAll(
            createInputGroup("Full Name", fullNameField),
            createInputGroup("Username", usernameField),
            createInputGroup("Email", emailField),
            createInputGroup("Password", passwordField),
            createInputGroup("Confirm Password", confirmPasswordField)
        );

        // Register button
        Button registerButton = new Button("Create Account");
        registerButton.setDefaultButton(true);

        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(46);

        registerButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-background-radius: 8;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        registerButton.setOnMouseEntered(e ->
            registerButton.setStyle(
                "-fx-background-color: #245747;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
            )
        );

        registerButton.setOnMouseExited(e ->
            registerButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;"
            )
        );

        registerButton.setOnAction(e -> handleRegistration());

        // Login link
        HBox loginLinkSection = new HBox(5);

        loginLinkSection.setAlignment(Pos.CENTER);

        Label loginText = new Label(
            "Already have an account?"
        );

        loginText.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;"
        );

        Hyperlink loginLink = new Hyperlink("Sign in");

        loginLink.setStyle(
            "-fx-text-fill: #245747;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        loginLink.setOnAction(e ->
            stage.getScene().setRoot(new LoginScreen(stage).getView())
        );

        loginLinkSection.getChildren().addAll(
            loginText,
            loginLink
        );

        registerSection.getChildren().addAll(
            welcomeSection,
            form,
            registerButton,
            loginLinkSection
        );

        HBox.setHgrow(registerSection, Priority.ALWAYS);

        mainContainer.getChildren().addAll(
            brandingSection,
            registerSection
        );

        root.getChildren().add(mainContainer);

        KeyboardNavigation.enable(root, List.of(
            fullNameField,
            usernameField,
            emailField,
            passwordField,
            confirmPasswordField,
            registerButton,
            loginLink
        ));
    }

    private TextField createField(String prompt) {

        TextField field = new TextField();

        field.setPromptText(prompt);
        field.setPrefHeight(42);

        styleInput(field);

        return field;
    }

    private VBox createInputGroup(String labelText, Control input) {

        VBox group = new VBox(5);

        Label label = new Label(labelText);

        label.setStyle(
            "-fx-text-fill: #29483C;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );

        group.getChildren().addAll(label, input);

        return group;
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

    private void handleRegistration() {

        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        try {

            authenticationService.register(
                    fullName,
                    username,
                    email,
                    password,
                    confirmPassword
            );

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Registration Successful",
                    "Your account has been created. You can now log in."
            );

            stage.getScene().setRoot(new LoginScreen(stage).getView());

        } catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Registration Failed",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Could not save your account. Please try again."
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
