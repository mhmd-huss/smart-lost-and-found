package com.smartlostfound.app;

import com.smartlostfound.ui.LoginScreen;
import com.smartlostfound.util.LanguageManager;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

        // Load the last language before constructing the login screen.
        LanguageManager.setLanguage(loadLastUsedLanguage());

        LoginScreen loginScreen = new LoginScreen(stage);

        Scene scene = new Scene(
            loginScreen.getView(),
            1000,
            650
        );

        scene.getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm()
        );

        stage.setTitle("Smart Lost & Found");
        stage.setScene(scene);
        stage.setMinWidth(850);
        stage.setMinHeight(550);
        stage.setMaximized(true);
        stage.show();
    }

    private static Path getLanguageFile() {
        return Path.of(
                System.getProperty("user.home"),
                ".smartlostfound",
                "language.txt"
        );
    }

    public static String loadLastUsedLanguage() {
        try {
            Path languageFile = getLanguageFile();

            if (Files.exists(languageFile)) {
                String language = Files.readString(
                        languageFile,
                        StandardCharsets.UTF_8
                ).trim();

                if ("ar".equals(language) || "en".equals(language)) {
                    return language;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return "en";
    }

    public static void saveLastUsedLanguage(String language) {
        String value = "ar".equals(language) ? "ar" : "en";

        try {
            Path languageFile = getLanguageFile();
            Files.createDirectories(languageFile.getParent());
            Files.writeString(
                    languageFile,
                    value,
                    StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
