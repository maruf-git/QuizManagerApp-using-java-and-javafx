package com.example.quizmanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonWriter;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CreateQuizController {

    @FXML private TextField titleField;
    @FXML private TextField courseCodeField;
    @FXML private TextField departmentField;
    @FXML private TextField sessionField;
    @FXML private DatePicker startDatePicker;
    @FXML private TextField startTimeField;
    @FXML private TextField durationField;
    @FXML private ListView<String> questionsListView;

    private List<Question> questions = new ArrayList<>();
    private String creatorEmail;
    private Quiz quizBeingEdited = null; // এডিট মোড ট্র্যাক করার জন্য
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .setPrettyPrinting()
            .create();

    // নতুন কুইজ তৈরির জন্য
    public void initData(String creatorEmail) {
        this.creatorEmail = creatorEmail;
        this.quizBeingEdited = null;
    }

    // বিদ্যমান কুইজ এডিট করার জন্য
    public void initDataForEdit(Quiz quiz) {
        this.quizBeingEdited = quiz;
        this.creatorEmail = quiz.getCreatorEmail();

        titleField.setText(quiz.getTitle());
        courseCodeField.setText(quiz.getCourseCode());
        departmentField.setText(quiz.getDepartment());
        sessionField.setText(quiz.getSession());
        startDatePicker.setValue(quiz.getStartDateTime().toLocalDate());
        startTimeField.setText(quiz.getStartDateTime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        durationField.setText(String.valueOf(quiz.getDurationMinutes()));

        if (quiz.getQuestions() != null) {
            this.questions.addAll(quiz.getQuestions());
        }
        updateQuestionsListView();
    }

    @FXML
    void handleAddQuestion(ActionEvent event) {
        // ... (আগের মতোই)
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("add-question-dialog.fxml"));
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Add a New Question");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(((Control)event.getSource()).getScene().getWindow());
            dialogStage.setScene(new Scene(loader.load()));
            dialogStage.showAndWait();
            AddQuestionDialogController controller = loader.getController();
            Question newQuestion = controller.getNewQuestion();
            if (newQuestion != null) {
                questions.add(newQuestion);
                updateQuestionsListView();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleSaveQuiz(ActionEvent event) {
        // ... (ভ্যালিডেশন আগের মতোই) ...

        try {
            String title = titleField.getText();
            String courseCode = courseCodeField.getText();
            String department = departmentField.getText();
            String session = sessionField.getText();
            LocalDateTime startDateTime = LocalDateTime.of(startDatePicker.getValue(), LocalTime.parse(startTimeField.getText(), DateTimeFormatter.ofPattern("HH:mm")));
            int duration = Integer.parseInt(durationField.getText());

            if (quizBeingEdited != null) { // Edit Mode
                quizBeingEdited.setTitle(title);
                quizBeingEdited.setCourseCode(courseCode);
                quizBeingEdited.setDepartment(department);
                quizBeingEdited.setSession(session);
                quizBeingEdited.setStartDateTime(startDateTime);
                quizBeingEdited.setDurationMinutes(duration);
                quizBeingEdited.setQuestions(this.questions);

                updateQuizInFile(quizBeingEdited);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Quiz has been updated successfully!");
            } else { // Create Mode
                Quiz newQuiz = new Quiz(title, courseCode, department, session, startDateTime, duration, creatorEmail, questions);
                appendQuizToFile(newQuiz);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Quiz has been saved successfully!");
            }
            closeWindow();
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Error", "An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateQuizInFile(Quiz updatedQuiz) throws IOException {
        List<Quiz> allQuizzes = readAllQuizzes();
        allQuizzes.removeIf(q -> q.getQuizId().equals(updatedQuiz.getQuizId())); // Remove old version
        allQuizzes.add(updatedQuiz); // Add updated version
        writeAllQuizzes(allQuizzes);
    }

    private void appendQuizToFile(Quiz newQuiz) throws IOException {
        List<Quiz> allQuizzes = readAllQuizzes();
        allQuizzes.add(newQuiz);
        writeAllQuizzes(allQuizzes);
    }

    private List<Quiz> readAllQuizzes() throws IOException {
        File quizzesFile = new File("quizzes.json");
        if (!quizzesFile.exists() || quizzesFile.length() == 0) return new ArrayList<>();
        try (FileReader reader = new FileReader(quizzesFile)) {
            Type type = new TypeToken<ArrayList<Quiz>>() {}.getType();
            List<Quiz> quizzes = gson.fromJson(reader, type);
            return quizzes == null ? new ArrayList<>() : quizzes;
        } catch (JsonSyntaxException e) {
            return new ArrayList<>();
        }
    }

    private void writeAllQuizzes(List<Quiz> quizzes) throws IOException {
        try (FileWriter writer = new FileWriter("quizzes.json")) {
            gson.toJson(quizzes, writer);
        }
    }

    // --- অনুপস্থিত হেল্পার মেথডগুলো এখানে যোগ করা হয়েছে ---

    @FXML
    void handleCancel(ActionEvent event) {
        closeWindow();
    }

    private void updateQuestionsListView() {
        questionsListView.getItems().clear();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            questionsListView.getItems().add((i + 1) + ". " + q.getQuestionText() + " (" + q.getMarks() + " Marks)");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) titleField.getScene().getWindow();
        stage.close();
    }
}

// --- অনুপস্থিত LocalDateTimeAdapter ক্লাসটি এখানে যোগ করা হয়েছে ---
class LocalDateTimeAdapter extends com.google.gson.TypeAdapter<LocalDateTime> {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public void write(JsonWriter out, LocalDateTime value) throws IOException {
        if (value == null) {
            out.nullValue();
        } else {
            out.value(formatter.format(value));
        }
    }

    @Override
    public LocalDateTime read(com.google.gson.stream.JsonReader in) throws IOException {
        if (in.peek() == com.google.gson.stream.JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        return LocalDateTime.parse(in.nextString(), formatter);
    }
}
