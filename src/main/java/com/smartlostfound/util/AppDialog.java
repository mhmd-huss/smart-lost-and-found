
package com.smartlostfound.util;

import java.util.Optional;

import javafx.geometry.Insets;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class AppDialog {

    private static final String BACKGROUND = "#F5F3EC";
    private static final String GREEN = "#183D32";
    private static final String TEXT = "#34483E";
    private static final String MUTED = "#78877F";
    private static final String BORDER = "#DCE4DD";

    private AppDialog() {
        // Utility class: prevent object creation.
    }

    // -------------------- SUCCESS --------------------

    public static void showSuccess(String title, String message) {
        showMessage(title, message, "✓", "#2E8B57");
    }

    // -------------------- ERROR --------------------

    public static void showError(String title, String message) {
        showMessage(title, message, "!", "#C94C4C");
    }

    // -------------------- WARNING --------------------

    public static void showWarning(String title, String message) {
        showMessage(title, message, "!", "#C18A2B");
    }

    // -------------------- INFORMATION --------------------

    public static void showInfo(String title, String message) {
        showMessage(title, message, "i", GREEN);
    }

    // -------------------- MESSAGE DIALOG --------------------

    private static void showMessage(
            String title,
            String message,
            String symbol,
            String accentColor) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ButtonType okButton = ButtonType.OK;
        dialog.getDialogPane().getButtonTypes().add(okButton);

        Label icon = new Label(symbol);
        icon.setMinSize(48, 48);
        icon.setAlignment(Pos.CENTER);
        icon.setStyle(
            "-fx-background-color: " + accentColor + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 23px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 50%;"
        );

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT + ";"
        );

        HBox content = new HBox(18, icon, messageLabel);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(20, 15, 15, 15));

        configureDialog(dialog.getDialogPane(), title);
        dialog.getDialogPane().setContent(content);

        styleButton(
            dialog.getDialogPane().lookupButton(okButton),
            true
        );

        dialog.showAndWait();
    }

    // -------------------- CONFIRMATION --------------------

    public static boolean showConfirmation(
            String title,
            String message) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ButtonType confirmButton = new ButtonType(
            "Confirm",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelButton = ButtonType.CANCEL;

        dialog.getDialogPane().getButtonTypes().addAll(
            confirmButton,
            cancelButton
        );

        Label messageLabel = new Label(message);
        messageLabel.setWrapText(true);
        messageLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT + ";"
        );

        VBox content = new VBox(messageLabel);
        content.setPadding(new Insets(20, 15, 15, 15));

        configureDialog(dialog.getDialogPane(), title);
        dialog.getDialogPane().setContent(content);

        styleButton(
            dialog.getDialogPane().lookupButton(confirmButton),
            true
        );

        styleButton(
            dialog.getDialogPane().lookupButton(cancelButton),
            false
        );

        Optional<ButtonType> result = dialog.showAndWait();

        return result.isPresent()
                && result.get() == confirmButton;
    }

    // -------------------- INPUT --------------------

    public static Optional<String> showInput(
            String title,
            String message,
            String prompt) {

        Dialog<String> dialog = new Dialog<>();

        dialog.setTitle(title);
        dialog.setHeaderText(null);

        ButtonType saveButton = new ButtonType(
            "Save",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelButton = ButtonType.CANCEL;

        dialog.getDialogPane().getButtonTypes().addAll(
            saveButton,
            cancelButton
        );

        Label messageLabel = new Label(message);
        messageLabel.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: " + TEXT + ";"
        );

        TextField inputField = new TextField();
        inputField.setPromptText(prompt);
        inputField.setPrefHeight(40);
        inputField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 7;" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-radius: 7;" +
            "-fx-padding: 0 10;"
        );

        VBox content = new VBox(12, messageLabel, inputField);
        content.setPadding(new Insets(20, 15, 15, 15));

        configureDialog(dialog.getDialogPane(), title);
        dialog.getDialogPane().setContent(content);

        styleButton(
            dialog.getDialogPane().lookupButton(saveButton),
            true
        );

        styleButton(
            dialog.getDialogPane().lookupButton(cancelButton),
            false
        );

        dialog.setResultConverter(button ->
            button == saveButton
                ? inputField.getText().trim()
                : null
        );

        dialog.setOnShown(event -> inputField.requestFocus());

        return dialog.showAndWait();
    }

    // -------------------- SHARED STYLING --------------------

    private static void configureDialog(
            DialogPane pane,
            String title) {

        pane.setPrefWidth(430);
        pane.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

        pane.setStyle(
            "-fx-background-color: " + BACKGROUND + ";" +
            "-fx-border-color: " + BORDER + ";" +
            "-fx-border-width: 1;" +
            "-fx-background-radius: 12;" +
            "-fx-border-radius: 12;"
        );

        pane.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );
    }

    private static void styleButton(Node node, boolean primary) {

        if (!(node instanceof Button)) {
            return;
        }

        Button button = (Button) node;

        button.setMinWidth(90);
        button.setPrefHeight(36);

        if (primary) {
            button.setDefaultButton(true);
            button.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
            );
        } else {
            button.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: " + GREEN + ";" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-font-size: 12px;" +
                "-fx-cursor: hand;"
            );
        }
    }
}
