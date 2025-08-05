package com.example.quizmanager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AddQuestionDialogController implements Initializable {

    @FXML
    private TextArea questionTextArea;
    @FXML
    private TextField marksField;
    @FXML
    private VBox optionsContainer;

    private Question newQuestion = null;
    private ToggleGroup optionsGroup = new ToggleGroup();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // প্রাথমিকভাবে দুটি অপশন যোগ করা
        addNewOptionField();
        addNewOptionField();
    }

    /**
     * ডাইনামিকভাবে একটি নতুন অপশন ইনপুট ফিল্ড যোগ করে।
     */
    @FXML
    void handleAddNewOption(ActionEvent event) {
        addNewOptionField();
    }

    private void addNewOptionField() {
        HBox optionRow = new HBox(10);
        optionRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        RadioButton radioButton = new RadioButton();
        radioButton.setToggleGroup(optionsGroup);

        TextField optionTextField = new TextField();
        optionTextField.setPromptText("Enter option text");
        HBox.setHgrow(optionTextField, javafx.scene.layout.Priority.ALWAYS); // Makes text field expand

        optionRow.getChildren().addAll(radioButton, optionTextField);
        optionsContainer.getChildren().add(optionRow);
    }

    /**
     * "Add Question" বাটনে ক্লিক করলে কল হয়।
     */
    @FXML
    void handleOk(ActionEvent event) {
        String questionText = questionTextArea.getText().trim();
        String marksText = marksField.getText().trim();

        // --- Input Validation ---
        if (questionText.isEmpty()) {
            showAlert("Validation Error", "Question text cannot be empty.");
            return;
        }
        if (marksText.isEmpty()) {
            showAlert("Validation Error", "Marks field cannot be empty.");
            return;
        }

        double marks;
        try {
            marks = Double.parseDouble(marksText);
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Marks must be a valid number.");
            return;
        }

        List<String> options = new ArrayList<>();
        int selectedIndex = -1;
        int currentIndex = 0;

        for (Node node : optionsContainer.getChildren()) {
            if (node instanceof HBox) {
                HBox row = (HBox) node;
                TextField optionField = (TextField) row.getChildren().get(1);
                String optionText = optionField.getText().trim();

                if (optionText.isEmpty()) {
                    showAlert("Validation Error", "All option fields must be filled.");
                    return;
                }
                options.add(optionText);

                RadioButton radio = (RadioButton) row.getChildren().get(0);
                if (radio.isSelected()) {
                    selectedIndex = currentIndex;
                }
                currentIndex++;
            }
        }

        if (options.size() < 2) {
            showAlert("Validation Error", "Please provide at least two options.");
            return;
        }
        if (selectedIndex == -1) {
            showAlert("Validation Error", "Please select a correct answer.");
            return;
        }

        // নতুন Question অবজেক্ট তৈরি করা
        this.newQuestion = new Question(questionText, options, selectedIndex, marks);

        // ডায়ালগ বন্ধ করা
        closeDialog();
    }

    /**
     * "Cancel" বাটনে ক্লিক করলে কল হয়।
     */
    @FXML
    void handleCancel(ActionEvent event) {
        closeDialog();
    }

    /**
     * CreateQuizController এই মেথড কল করে নতুন প্রশ্নটি সংগ্রহ করবে।
     */
    public Question getNewQuestion() {
        return newQuestion;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeDialog() {
        Stage stage = (Stage) questionTextArea.getScene().getWindow();
        stage.close();
    }
}
