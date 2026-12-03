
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
import javafx.geometry.NodeOrientation;
import com.smartlostfound.util.LanguageManager;

import java.sql.SQLException;
import com.smartlostfound.util.AppDialog;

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

        boolean arabic = LanguageManager.isArabic();

        NodeOrientation orientation = arabic
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT;

        root = new StackPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Main horizontal card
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

        Label logo = new Label(
            LanguageManager.get("register.logo")
        );

        logo.setTextFill(Color.web("#D6AA57"));
        logo.setFont(Font.font("Segoe UI", 16));
        logo.setStyle("-fx-font-weight: bold;");

        Region spacer1 = new Region();
        VBox.setVgrow(spacer1, Priority.ALWAYS);

        Label heading1 = new Label(
            LanguageManager.get("register.heading1")
        );

        heading1.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label heading2 = new Label(
            LanguageManager.get("register.heading2")
        );

        heading2.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 35px;" +
            "-fx-font-weight: bold;"
        );

        Label description = new Label(
            LanguageManager.get("register.description")
        );

        description.setWrapText(true);

        description.setStyle(
            "-fx-text-fill: #D5E0D9;" +
            "-fx-font-size: 14px;" +
            "-fx-line-spacing: 5px;"
        );

        Region spacer2 = new Region();
        VBox.setVgrow(spacer2, Priority.ALWAYS);

        Label footer = new Label(
            LanguageManager.get("register.footer")
        );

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
        registerSection.setNodeOrientation(orientation);
        registerSection.setPrefWidth(570);
        registerSection.setPadding(new Insets(35, 60, 35, 60));
        registerSection.setAlignment(Pos.CENTER);

        registerSection.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 0 18 18 0;"
        );

        // Heading
        VBox welcomeSection = new VBox(7);
        welcomeSection.setNodeOrientation(orientation);
        welcomeSection.setAlignment(
            arabic ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT
        );

        Label welcomeLabel = new Label(
            LanguageManager.get("register.title")
        );

        welcomeLabel.setStyle(
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            LanguageManager.get("register.subtitle")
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
        fullNameField = createField(
            LanguageManager.get("register.fullName.prompt")
        );

        usernameField = createField(
            LanguageManager.get("register.username.prompt")
        );

        emailField = createField(
            LanguageManager.get("register.email.prompt")
        );

        passwordField = new PasswordField();
        passwordField.setPromptText(
            LanguageManager.get("register.password.prompt")
        );
        passwordField.setPrefHeight(42);
        styleInput(passwordField);

        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText(
            LanguageManager.get("register.confirmPassword.prompt")
        );
        confirmPasswordField.setPrefHeight(42);
        styleInput(confirmPasswordField);

        // Form
        VBox form = new VBox(10);
        form.setNodeOrientation(orientation);

        form.getChildren().addAll(
            createInputGroup(
                LanguageManager.get("register.fullName"),
                fullNameField
            ),
            createInputGroup(
                LanguageManager.get("register.username"),
                usernameField
            ),
            createInputGroup(
                LanguageManager.get("register.email"),
                emailField
            ),
            createInputGroup(
                LanguageManager.get("register.password"),
                passwordField
            ),
            createInputGroup(
                LanguageManager.get("register.confirmPassword"),
                confirmPasswordField
            )
        );

        // Register button
        Button registerButton = new Button(
            LanguageManager.get("register.createAccount")
        );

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
        loginLinkSection.setNodeOrientation(orientation);
        loginLinkSection.setAlignment(Pos.CENTER);

        Label loginText = new Label(
            LanguageManager.get("register.haveAccount")
        );

        loginText.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 13px;"
        );

        Hyperlink loginLink = new Hyperlink(
            LanguageManager.get("register.signIn")
        );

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

        // Assemble registration section
        registerSection.getChildren().addAll(
            welcomeSection,
            form,
            registerButton,
            loginLinkSection
        );

        HBox.setHgrow(registerSection, Priority.ALWAYS);

        // Assemble main container
        mainContainer.getChildren().addAll(
            brandingSection,
            registerSection
        );

        root.getChildren().add(mainContainer);

        // Preserve keyboard navigation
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
                    LanguageManager.get("register.success"),
                    LanguageManager.get("register.success.message")
            );

            stage.getScene().setRoot(new LoginScreen(stage).getView());

        } catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    LanguageManager.get("register.failed"),
                    e.getMessage()
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    LanguageManager.get("register.databaseError"),
                    LanguageManager.get("register.databaseError.message")
            );

            e.printStackTrace();
        }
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

    public Parent getView() {
        return root;
    }
}
