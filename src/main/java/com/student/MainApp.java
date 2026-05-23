package com.student;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * MainApp — JavaFX application entry point.
 * Loads the primary FXML layout and launches the main window.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/student/main.fxml")
        );
        Scene scene = new Scene(loader.load(), 800, 560);

        // Optional: attach a global CSS stylesheet
        scene.getStylesheets().add(
                getClass().getResource("/com/student/styles.css").toExternalForm()
        );

        primaryStage.setTitle("Student Record Management System");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
