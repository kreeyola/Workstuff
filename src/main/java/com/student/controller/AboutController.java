package com.student.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class AboutController {

    @FXML private Label lblVersion;
    @FXML
    public void initialize() {
        lblVersion.setText("Version 1.0.0");
    }

    /** Closes the About window when the Close button is clicked. */
    @FXML
    private void closeWindow() {
        Stage stage = (Stage) lblVersion.getScene().getWindow();
        stage.close();
    }
}
