package com.example.quizmanager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.net.URL;
import java.util.ResourceBundle;

public class SignUpController implements Initializable {

    private static final String USERS_FILE_PATH = "users.txt";

    @FXML
    private ImageView profileImageView;

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<String> departmentComboBox;

    @FXML
    private ComboBox<String> roleComboBox;

    @FXML
    private VBox studentFieldsContainer;

    @FXML
    private TextField studentIdField;

    @FXML
    private TextField sessionField;

    @FXML
    private Button registerButton;

    // সিলেক্ট করা ছবির পাথ সংরক্ষণ করার জন্য একটি ভেরিয়েবল
    private String profileImagePath = null;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        departmentComboBox.getItems().addAll("CSE", "EEE", "ECE");
        roleComboBox.getItems().addAll("Student", "Teacher");

        studentFieldsContainer.setVisible(false);
        studentFieldsContainer.setManaged(false);
    }

    /**
     * "Upload Photo" বাটনে ক্লিক করলে এই মেথডটি কল হবে।
     */
    @FXML
    void handleUploadPhoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Photo");
        // শুধুমাত্র নির্দিষ্ট ধরনের ইমেজ ফাইল ফিল্টার করার জন্য
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        // ফাইল চوزر ডায়ালগটি দেখানো হচ্ছে
        File selectedFile = fileChooser.showOpenDialog(profileImageView.getScene().getWindow());

        if (selectedFile != null) {
            // ফাইলের পাথ URI ফরম্যাটে সংরক্ষণ করা হচ্ছে
            profileImagePath = selectedFile.toURI().toString();

            // ImageView এ ছবিটি দেখানো হচ্ছে
            Image image = new Image(profileImagePath);
            profileImageView.setImage(image);
        }
    }

    @FXML
    void handleRoleChange(ActionEvent event) {
        String selectedRole = roleComboBox.getValue();
        boolean isStudent = "Student".equals(selectedRole);

        studentFieldsContainer.setVisible(isStudent);
        studentFieldsContainer.setManaged(isStudent);
    }

    @FXML
    void handleRegister(ActionEvent event) {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String department = departmentComboBox.getValue();
        String role = roleComboBox.getValue();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || department == null || role == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill in all required fields.");
            return;
        }

        if ("Student".equals(role) && (studentIdField.getText().isEmpty() || sessionField.getText().isEmpty())) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Student ID and Session are required for students.");
            return;
        }

        try {
            if (isEmailRegistered(email)) {
                showAlert(Alert.AlertType.ERROR, "Registration Failed", "This email is already registered. Please login.");
                return;
            }
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "File Error", "Could not check user data.");
            e.printStackTrace();
            return;
        }

        String studentId = "Student".equals(role) ? studentIdField.getText() : "N/A";
        String session = "Student".equals(role) ? sessionField.getText() : "N/A";
        // যদি কোনো ছবি আপলোড না করা হয়, তাহলে "N/A" সেভ হবে
        String imagePath = (profileImagePath != null) ? profileImagePath : "N/A";

        // নতুন CSV ফরম্যাট: ছবির পাথ শেষে যোগ করা হয়েছে
        String userData = String.join(",", email, password, name, department, role, studentId, session, imagePath);

        try {
            saveUser(userData);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Sign Up Successful!");
            alert.setContentText("You can now log in with your credentials.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    switchToLoginPage();
                }
            });

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "File Error", "Failed to save user data.");
            e.printStackTrace();
        }
    }

    private boolean isEmailRegistered(String email) throws IOException {
        File usersFile = new File(USERS_FILE_PATH);
        if (!usersFile.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(usersFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 0 && parts[0].equals(email)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void saveUser(String userData) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE_PATH, true))) {
            writer.write(userData);
            writer.newLine();
        }
    }

    private void switchToLoginPage() {
        try {
            
            
            
            FXMLLoader fxmlLoader = new FXMLLoader(QuizApp.class.getResource("login.fxml"));
            Scene scene = new Scene(fxmlLoader.load(),600,600);
            Stage stage = (Stage) registerButton.getScene().getWindow();
            stage.setTitle("QuizManager - Login");
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load the login page.");
        }
    }

    @FXML
    void handleLoginLink(ActionEvent event) {
        switchToLoginPage();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
