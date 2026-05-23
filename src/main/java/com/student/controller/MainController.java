package com.student.controller;

import com.student.db.DBConnection;
import com.student.model.Student;
import com.student.model.YearLevel;
import com.student.util.AlertUtil;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.*;

public class MainController {

    @FXML private TextField            txtName;
    @FXML private TextField            txtCourse;
    @FXML private ChoiceBox<YearLevel> cbYear;
    @FXML private Button               btnAdd;
    @FXML private Button               btnUpdate;
    @FXML private Button               btnDelete;
    @FXML private Button               btnClear;
    @FXML private Button               btnAbout;
    @FXML private TableView<Student>            table;
    @FXML private TableColumn<Student, Integer> colId;
    @FXML private TableColumn<Student, String>  colName;
    @FXML private TableColumn<Student, String>  colCourse;
    @FXML private TableColumn<Student, String>  colYear;
    @FXML private Label lblStatus;

    private final ObservableList<Student> studentList = FXCollections.observableArrayList();
    private Connection conn;
    private int selectedId = -1;

    @FXML
    public void initialize() {
        cbYear.getItems().setAll(YearLevel.values());

        // Disable Update/Delete until a row is selected
        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);

        conn = DBConnection.connect();
        if (conn == null) {
            setStatus("Database not connected. Check .env file.");
            return;
        }
        setStatus("Connected to Supabase database.");

        colId.setCellValueFactory(data -> data.getValue().idProperty().asObject());
        colName.setCellValueFactory(data -> data.getValue().nameProperty());
        colCourse.setCellValueFactory(data -> data.getValue().courseProperty());
        colYear.setCellValueFactory(data -> data.getValue().yearLevelProperty());

        loadData();

        // Enable/disable Update+Delete based on selection
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasSelection = newVal != null;
            btnUpdate.setDisable(!hasSelection);
            btnDelete.setDisable(!hasSelection);
        });

        table.setOnMouseClicked(e -> {
            Student selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                selectedId = selected.getId();
                txtName.setText(selected.getName());
                txtCourse.setText(selected.getCourse());
                cbYear.setValue(YearLevel.fromString(selected.getYearLevel()));
                setStatus("Selected: " + selected.getName() + " (ID: " + selectedId + ")");
            }
        });
    }

    private void loadData() {
        studentList.clear();
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM students ORDER BY id");
            while (rs.next()) {
                studentList.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("course"),
                        rs.getString("year_level")
                ));
            }
            table.setItems(studentList);
            setStatus("Loaded " + studentList.size() + " student record(s).");
        } catch (SQLException e) {
            setStatus("Error loading data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void addStudent() {
        if (conn == null) { AlertUtil.showError("No Connection", "Not connected to database."); return; }
        if (!validateInputs()) return;
        try {
            PreparedStatement pst = conn.prepareStatement("INSERT INTO students(name, course, year_level) VALUES (?, ?, ?)");
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());
            pst.setString(3, cbYear.getValue().toString());
            pst.executeUpdate();
            setStatus("Student \"" + txtName.getText().trim() + "\" added successfully.");
            loadData();
            clearFields();
        } catch (SQLException e) {
            AlertUtil.showError("Add Failed", "Could not add student: " + e.getMessage());
        }
    }

    @FXML
    private void updateStudent() {
        if (conn == null) { AlertUtil.showError("No Connection", "Not connected to database."); return; }
        if (selectedId == -1) { AlertUtil.showWarning("No Selection", "Please select a student to update."); return; }
        if (!validateInputs()) return;
        try {
            PreparedStatement pst = conn.prepareStatement("UPDATE students SET name=?, course=?, year_level=? WHERE id=?");
            pst.setString(1, txtName.getText().trim());
            pst.setString(2, txtCourse.getText().trim());
            pst.setString(3, cbYear.getValue().toString());
            pst.setInt(4, selectedId);
            pst.executeUpdate();
            setStatus("Student ID " + selectedId + " updated.");
            loadData();
            clearFields();
        } catch (SQLException e) {
            AlertUtil.showError("Update Failed", "Could not update student: " + e.getMessage());
        }
    }

    @FXML
    private void deleteStudent() {
        if (conn == null) { AlertUtil.showError("No Connection", "Not connected to database."); return; }
        if (selectedId == -1) { AlertUtil.showWarning("No Selection", "Please select a student to delete."); return; }
        if (!AlertUtil.showConfirm("Confirm Delete", "Delete \"" + txtName.getText().trim() + "\"? This cannot be undone.")) return;
        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM students WHERE id=?");
            pst.setInt(1, selectedId);
            pst.executeUpdate();
            setStatus("Student \"" + txtName.getText().trim() + "\" deleted.");
            loadData();
            clearFields();
        } catch (SQLException e) {
            AlertUtil.showError("Delete Failed", "Could not delete student: " + e.getMessage());
        }
    }

    @FXML
    private void clearFields() {
        txtName.clear();
        txtCourse.clear();
        cbYear.setValue(null);
        selectedId = -1;
        table.getSelectionModel().clearSelection();
        btnUpdate.setDisable(true);
        btnDelete.setDisable(true);
        setStatus("Fields cleared. Ready to add a new record.");
    }

    @FXML
    private void openAbout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/student/about.fxml"));
            Stage aboutStage = new Stage();
            aboutStage.setTitle("About — Student Management System");
            aboutStage.setScene(new Scene(loader.load(), 420, 300));
            aboutStage.setResizable(false);
            aboutStage.initModality(Modality.APPLICATION_MODAL);
            aboutStage.showAndWait();
        } catch (Exception e) {
            AlertUtil.showError("Error", "Could not open About window: " + e.getMessage());
        }
    }

    private boolean validateInputs() {
        if (txtName.getText().trim().isEmpty()) { AlertUtil.showWarning("Validation Error", "Name cannot be empty."); txtName.requestFocus(); return false; }
        if (txtCourse.getText().trim().isEmpty()) { AlertUtil.showWarning("Validation Error", "Course cannot be empty."); txtCourse.requestFocus(); return false; }
        if (cbYear.getValue() == null) { AlertUtil.showWarning("Validation Error", "Please select a Year Level."); return false; }
        return true;
    }

    private void setStatus(String message) {
        if (lblStatus != null) lblStatus.setText(message);
    }
}