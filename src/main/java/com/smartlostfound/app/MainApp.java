package com.smartlostfound.app;

import com.smartlostfound.ui.LoginScreen;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {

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

    public static void main(String[] args) {
        launch(args);
    }
}