package com.example.quizmanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class TakeQuizController {

    @FXML private Label quizTitleLabel, timerLabel, questionNumberLabel, questionTextLabel;
    @FXML private VBox optionsVBox;
    @FXML private FlowPane questionNavPane;
    @FXML private Button prevButton, nextButton;

    private Quiz currentQuiz;
    private StudentDashboardController.User student;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private final Map<Integer, Integer> studentAnswers = new HashMap<>();

    private Timeline timeline;
    private long timeRemainingSeconds;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .setPrettyPrinting().create();

    public void initData(Quiz quiz, StudentDashboardController.User student) {
        this.currentQuiz = quiz;
        this.student = student;
        this.questions = quiz.getQuestions();

        LocalDateTime quizEnd = quiz.getStartDateTime().plusMinutes(quiz.getDurationMinutes());
        long secondsLeft = ChronoUnit.SECONDS.between(LocalDateTime.now(), quizEnd);
        this.timeRemainingSeconds = Math.max(secondsLeft, 0);

        quizTitleLabel.setText(quiz.getTitle());
        setupQuestionNavigation();
        displayQuestion(0);
        startTimer();
        Stage stage = (Stage) timerLabel.getScene().getWindow();
        stage.setOnCloseRequest(event -> {
            if (timeline != null) timeline.stop();
        });
    }

    private void displayQuestion(int index) {
        saveCurrentAnswer();
        currentQuestionIndex = index;
        Question q = questions.get(index);

        questionNumberLabel.setText("Question " + (index + 1) + " of " + questions.size() + " (" + q.getMarks() + " Marks)");
        questionTextLabel.setText(q.getQuestionText());

        optionsVBox.getChildren().clear();
        ToggleGroup toggleGroup = new ToggleGroup();
        for (int i = 0; i < q.getOptions().size(); i++) {
            RadioButton rb = new RadioButton(q.getOptions().get(i));
            rb.setToggleGroup(toggleGroup);
            rb.setUserData(i);
            optionsVBox.getChildren().add(rb);
            if (studentAnswers.getOrDefault(index, -1) == i) {
                rb.setSelected(true);
            }
        }
        updateNavButtonsState();
    }

    private void saveCurrentAnswer() {
        if (!optionsVBox.getChildren().isEmpty()) {
            ToggleGroup group = ((RadioButton) optionsVBox.getChildren().get(0)).getToggleGroup();
            if (group != null && group.getSelectedToggle() != null) {
                int selectedIndex = (int) group.getSelectedToggle().getUserData();
                studentAnswers.put(currentQuestionIndex, selectedIndex);
                Button navBtn = (Button) questionNavPane.getChildren().get(currentQuestionIndex);
                navBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
            }
        }
    }

    private void startTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timeRemainingSeconds--;
            timerLabel.setText(formatTime(timeRemainingSeconds));
            if (timeRemainingSeconds <= 0) {
                timeline.stop();
                handleSubmitQuiz(true); // Auto-submit
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private String formatTime(long seconds) {
        long min = seconds / 60;
        long sec = seconds % 60;
        return String.format("%02d:%02d", min, sec);
    }

    private void setupQuestionNavigation() {
        questionNavPane.getChildren().clear();
        for (int i = 0; i < questions.size(); i++) {
            Button btn = new Button(String.valueOf(i + 1));
            final int idx = i;
            btn.setOnAction(e -> displayQuestion(idx));
            questionNavPane.getChildren().add(btn);
        }
    }

    private void updateNavButtonsState() {
        prevButton.setDisable(currentQuestionIndex == 0);
        nextButton.setDisable(currentQuestionIndex == questions.size() - 1);
    }

    @FXML void handleNext() { if (currentQuestionIndex < questions.size() - 1) displayQuestion(currentQuestionIndex + 1); }
    @FXML void handlePrev() { if (currentQuestionIndex > 0) displayQuestion(currentQuestionIndex - 1); }

    @FXML // Make this public to be accessible by FXML
    void handleSubmitButtonAction() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to submit?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            handleSubmitQuiz(false); // Manual submit
        }
    }

    private void handleSubmitQuiz(boolean isAutoSubmit) {
        if (timeline != null) timeline.stop();
        saveCurrentAnswer();

        Map<String, Integer> finalAnswers = new HashMap<>();
        studentAnswers.forEach((k, v) -> finalAnswers.put(questions.get(k).getId(), v));

        QuizAttempt attempt = new QuizAttempt(UUID.randomUUID().toString(), currentQuiz.getQuizId(), student.email, finalAnswers);
        saveAttemptToFile(attempt);

        if (!isAutoSubmit) {
            new Alert(Alert.AlertType.INFORMATION, "Quiz submitted successfully!").showAndWait();
        }

        ((Stage) timerLabel.getScene().getWindow()).close();
    }

    @SuppressWarnings("unchecked")
    private void saveAttemptToFile(QuizAttempt attempt) {
        File file = new File("quiz_attempts.json");
        List<QuizAttempt> attempts;

        if (file.exists() && file.length() > 0) {
            try (FileReader reader = new FileReader(file)) {
                Type type = new TypeToken<ArrayList<QuizAttempt>>() {}.getType();
                attempts = gson.fromJson(reader, type);
            } catch (IOException | JsonSyntaxException e) {
                e.printStackTrace();
                attempts = new ArrayList<>(); // Fallback to new list on error
            }
        } else {
            attempts = new ArrayList<>();
        }

        if (attempts == null) { // Handle case where file exists but is empty/invalid JSON leading to null
            attempts = new ArrayList<>();
        }

        attempts.removeIf(a -> a.getQuizId().equals(attempt.getQuizId()) && a.getStudentEmail().equals(attempt.getStudentEmail()));
        attempts.add(attempt);

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(attempts, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
