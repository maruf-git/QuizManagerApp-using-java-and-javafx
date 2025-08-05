package com.example.quizmanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class TeacherDashboardController implements Initializable {

    @FXML private ImageView profileImageView;
    @FXML private Label nameLabel, emailLabel, departmentLabel, roleLabel;
    @FXML private Button logoutButton;
    @FXML private ComboBox<String> statusFilterComboBox, departmentFilterComboBox;
    @FXML private TextField sessionFilterField;
    @FXML private VBox quizListContainer;

    private String teacherEmail;
    private List<Quiz> allQuizzesForTeacher = new ArrayList<>();
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .setPrettyPrinting().create();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        statusFilterComboBox.getItems().addAll("All", "Pending", "Ongoing", "Completed");
        statusFilterComboBox.setValue("All");
    }

    public void initData(String[] userInfo) {
        if (userInfo == null || userInfo.length < 8) return;
        this.teacherEmail = userInfo[0];
        nameLabel.setText(userInfo[2]);
        emailLabel.setText(this.teacherEmail);
        departmentLabel.setText("Department: " + userInfo[3]);
        roleLabel.setText("Role: " + userInfo[4]);
        String imagePath = userInfo[7];
        if (imagePath != null && !imagePath.equals("N/A")) {
            try {
                profileImageView.setImage(new Image(imagePath));
            } catch (Exception e) {
                System.err.println("Could not load profile image");
            }
        }
        loadAndDisplayQuizzes();
    }

    private void loadAndDisplayQuizzes() {
        loadQuizzesForTeacher();
        populateDepartmentFilter();
        applyFilters();
    }

    private void loadQuizzesForTeacher() {
        this.allQuizzesForTeacher = readQuizzesFromFile().stream()
                .filter(quiz -> this.teacherEmail.equals(quiz.getCreatorEmail()))
                .collect(Collectors.toList());
    }

    private void populateDepartmentFilter() {
        departmentFilterComboBox.getItems().clear();
        departmentFilterComboBox.getItems().add("All");
        departmentFilterComboBox.getItems().addAll(
                allQuizzesForTeacher.stream().map(Quiz::getDepartment).distinct().sorted().toList()
        );
        departmentFilterComboBox.setValue("All");
    }

    @FXML
    private void applyFilters() {
        String statusFilter = statusFilterComboBox.getValue();
        String departmentFilter = departmentFilterComboBox.getValue();
        String sessionFilter = sessionFilterField.getText().trim().toLowerCase();
        List<Quiz> filteredQuizzes = allQuizzesForTeacher.stream()
                .filter(q -> "All".equals(statusFilter) || getQuizStatus(q).equalsIgnoreCase(statusFilter))
                .filter(q -> "All".equals(departmentFilter) || q.getDepartment().equalsIgnoreCase(departmentFilter))
                .filter(q -> sessionFilter.isEmpty() || q.getSession().toLowerCase().contains(sessionFilter))
                .toList();
        displayQuizzes(filteredQuizzes);
    }

    private void displayQuizzes(List<Quiz> quizzesToDisplay) {
        quizListContainer.getChildren().clear();
        for (Quiz quiz : quizzesToDisplay) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("quiz-list-item.fxml"));
                Node quizCard = loader.load();
                Label quizTitleLabel = (Label) quizCard.lookup("#quizTitleLabel");
                Label statusLabel = (Label) quizCard.lookup("#statusLabel");
                Label detailsLabel = (Label) quizCard.lookup("#detailsLabel");
                HBox actionButtonContainer = (HBox) quizCard.lookup("#actionButtonContainer");

                quizTitleLabel.setText(quiz.getTitle());
                detailsLabel.setText("Course: " + quiz.getCourseCode() + " | Dept: " + quiz.getDepartment() + " | Session: " + quiz.getSession());

                String status = getQuizStatus(quiz);
                statusLabel.setText(status);
                actionButtonContainer.getChildren().clear();

                Button detailsButton = new Button("See Details");
                detailsButton.setOnAction(e -> handleSeeDetails(quiz));
                actionButtonContainer.getChildren().add(detailsButton);

                switch (status) {
                    case "Pending" -> {
                        statusLabel.setStyle("-fx-background-color: #ffc107; -fx-padding: 3px 8px; -fx-background-radius: 10px;");
                        Button editButton = new Button("Edit");
                        Button cancelButton = new Button("Cancel");
                        editButton.setOnAction(e -> handleEditQuiz(quiz));
                        cancelButton.setOnAction(e -> handleCancelQuiz(quiz));
                        actionButtonContainer.getChildren().addAll(editButton, cancelButton);
                    }
                    case "Ongoing" -> statusLabel.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-padding: 3px 8px; -fx-background-radius: 10px;");
                    case "Completed" -> {
                        statusLabel.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-padding: 3px 8px; -fx-background-radius: 10px;");
                        Button resultButton = new Button("Results");
                        resultButton.setOnAction(e -> handleResults(quiz));
                        actionButtonContainer.getChildren().add(resultButton);
                    }
                }

                quizListContainer.getChildren().add(quizCard);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String getQuizStatus(Quiz quiz) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(quiz.getStartDateTime())) return "Pending";
        if (now.isAfter(quiz.getStartDateTime().plusMinutes(quiz.getDurationMinutes()))) return "Completed";
        return "Ongoing";
    }

    // --- Action Handlers ---

    @FXML
    void handleCreateQuiz(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("create-quiz.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Create a New Quiz");
            stage.setScene(new Scene(loader.load()));
            CreateQuizController controller = loader.getController();
            controller.initData(this.teacherEmail);
            stage.showAndWait();
            loadAndDisplayQuizzes();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleSeeDetails(Quiz quiz) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("quiz-details-dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Quiz Details");
            dialogStage.initOwner(quizListContainer.getScene().getWindow());
            dialogStage.setScene(new Scene(loader.load()));
            QuizDetailsDialogController controller = loader.getController();
            controller.loadQuizDetails(quiz);
            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleEditQuiz(Quiz quiz) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("create-quiz.fxml"));
            Stage stage = new Stage();
            stage.setTitle("Edit Quiz");
            stage.setScene(new Scene(loader.load()));
            CreateQuizController controller = loader.getController();
            controller.initDataForEdit(quiz);
            stage.showAndWait();
            loadAndDisplayQuizzes();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleCancelQuiz(Quiz quiz) {
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirm Cancellation");
        confirmationAlert.setHeaderText("Are you sure you want to cancel this quiz?");
        confirmationAlert.setContentText("Quiz: " + quiz.getTitle() + "\nThis action cannot be undone.");

        Optional<ButtonType> result = confirmationAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                List<Quiz> allQuizzes = readQuizzesFromFile();
                boolean removed = allQuizzes.removeIf(q -> q.getQuizId().equals(quiz.getQuizId()));
                if (removed) {
                    writeQuizzesToFile(allQuizzes);
                    loadAndDisplayQuizzes();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "The quiz has been successfully cancelled.");
                } else {
                    showAlert(Alert.AlertType.WARNING, "Not Found", "The quiz could not be found to cancel.");
                }
            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "File Error", "Could not update the quizzes file.");
                e.printStackTrace();
            }
        }
    }

    private void handleResults(Quiz quiz) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("results-dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Quiz Results: " + quiz.getTitle());
            dialogStage.initOwner(quizListContainer.getScene().getWindow());
            dialogStage.setScene(new Scene(loader.load()));
            ResultsDialogController controller = loader.getController();
            controller.loadResults(quiz);
            dialogStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(QuizApp.class.getResource("login.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setTitle("QuizManager - Login");
            stage.setScene(scene);
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Helper Methods ---

    private List<Quiz> readQuizzesFromFile() {
        File quizzesFile = new File("quizzes.json");
        if (!quizzesFile.exists() || quizzesFile.length() == 0) return new ArrayList<>();
        try (FileReader reader = new FileReader(quizzesFile)) {
            Type type = new TypeToken<ArrayList<Quiz>>() {}.getType();
            List<Quiz> quizzes = gson.fromJson(reader, type);
            return quizzes != null ? quizzes : new ArrayList<>();
        } catch (IOException | JsonSyntaxException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private void writeQuizzesToFile(List<Quiz> quizzes) throws IOException {
        try (FileWriter writer = new FileWriter("quizzes.json")) {
            gson.toJson(quizzes, writer);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
