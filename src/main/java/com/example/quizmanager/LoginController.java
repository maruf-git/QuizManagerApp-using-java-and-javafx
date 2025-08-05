package com.example.quizmanager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class LoginController {

    private static final String USERS_FILE_PATH = "users.txt";

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    @FXML
    void handleLoginButtonAction(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email and password cannot be empty.");
            return;
        }

        try {
            String[] userInfo = validateLogin(email, password);

            if (userInfo != null) {
                // লগইন সফল
                errorLabel.setText(""); // আগের এরর মেসেজ মুছে ফেলা
                String role = userInfo[4]; // CSV অনুযায়ী রোলের ইন্ডেক্স 4

                if ("Student".equals(role)) {
                    // স্টুডেন্ট ড্যাশবোর্ডে ডেটা সহ ন্যাভিগেট করা
                    switchToStudentDashboard(userInfo);
                } else if ("Teacher".equals(role)) {
                    // টিচার ড্যাশবোর্ডে ডেটা সহ ন্যাভিগেট করা
                    switchToTeacherDashboard(userInfo);
                }
            } else {
                // লগইন ব্যর্থ
                errorLabel.setText("Invalid credentials. Please try again.");
            }
        } catch (IOException e) {
            errorLabel.setText("Error reading user data.");
            e.printStackTrace();
        }
    }

    /**
     * users.txt ফাইল থেকে ইমেইল ও পাসওয়ার্ড ভ্যালিডেট করে।
     * সফল হলে ইউজারের সম্পূর্ণ ডেটা একটি String অ্যারে হিসেবে রিটার্ন করে, অন্যথায় null।
     */
    private String[] validateLogin(String email, String password) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                // CSV ফরম্যাট: email,password,name,department,role,studentId,session,imagePath
                if (parts.length >= 2 && parts[0].equals(email) && parts[1].equals(password)) {
                    return parts; // সম্পূর্ণ ইউজার ডেটা রিটার্ন করা
                }
            }
        }
        return null; // কোনো ম্যাচ পাওয়া যায়নি
    }

    private void switchToStudentDashboard(String[] userInfo) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(QuizApp.class.getResource("student-dashboard.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            // ড্যাশবোর্ড কন্ট্রোলার এর ইন্সট্যান্স নেওয়া
            StudentDashboardController controller = fxmlLoader.getController();
            // কন্ট্রোলারে ইউজার ডেটা পাঠানো
            controller.initData(userInfo);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle("QuizManager - Student Dashboard");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            errorLabel.setText("Error: Could not load the student dashboard.");
            e.printStackTrace();
        }
    }

    private void switchToTeacherDashboard(String[] userInfo) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(QuizApp.class.getResource("teacher-dashboard.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            // ড্যাশবোর্ড কন্ট্রোলার এর instance নেওয়া
            TeacherDashboardController controller = fxmlLoader.getController();
            // কন্ট্রোলারে ইউজার ডেটা পাঠানো
            controller.initData(userInfo);

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle("QuizManager - Teacher Dashboard");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            errorLabel.setText("Error: Could not load the teacher dashboard.");
            e.printStackTrace();
        }
    }


    @FXML
    void handleSignUpLinkAction(ActionEvent event) {
        // সাইন-আপ পেজে যাওয়ার জন্য আলাদা মেথড
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(QuizApp.class.getResource("signup.fxml"));
            Scene scene = new Scene(fxmlLoader.load(),600,750);
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle("QuizManager - Sign Up");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            errorLabel.setText("Error: Could not load the signup page.");
            e.printStackTrace();
        }
    }
}
