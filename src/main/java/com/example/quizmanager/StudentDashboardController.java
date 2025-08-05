package com.example.quizmanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;

public class StudentDashboardController {

    @FXML private ImageView profileImageView;
    @FXML private Label nameLabel, studentIdLabel, departmentLabel, sessionLabel;
    @FXML private Button logoutButton;
    @FXML private VBox activeQuizzesContainer;
    @FXML private VBox pastQuizzesContainer;

    private User loggedInStudent;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    public void initData(String[] userInfo) {
        if (userInfo == null || userInfo.length < 8) return;
        this.loggedInStudent = new User(userInfo);
        nameLabel.setText(loggedInStudent.name);
        studentIdLabel.setText("ID: " + loggedInStudent.studentId);
        departmentLabel.setText("Dept: " + loggedInStudent.department);
        sessionLabel.setText("Session: " + loggedInStudent.session);
        if (loggedInStudent.imagePath != null && !loggedInStudent.imagePath.equals("N/A")) {
            try {
                DropShadow ds = new DropShadow(5, Color.rgb(0, 0, 0, 0.1));
                profileImageView.setEffect(ds);
                profileImageView.setImage(new Image(loggedInStudent.imagePath));
            } catch (Exception ignored) {}
        }
        refreshQuizList();
    }

    private void refreshQuizList() {
        List<QuizAttempt> attempts = loadAttempts();
        List<Quiz> allQuizzes = readAllQuizzesFromFile();
        List<Quiz> relevantQuizzes = allQuizzes.stream()
                .filter(q -> q.getDepartment().equals(loggedInStudent.department) && q.getSession().equals(loggedInStudent.session))
                .toList();

        LocalDateTime now = LocalDateTime.now();
        List<Quiz> pending = new ArrayList<>(), ongoing = new ArrayList<>(), submitted = new ArrayList<>(), completed = new ArrayList<>();
        for (Quiz q : relevantQuizzes) {
            boolean hasAttempt = attempts.stream().anyMatch(a -> a.getQuizId().equals(q.getQuizId()) && a.getStudentEmail().equals(loggedInStudent.email));
            String status = getQuizStatus(q, hasAttempt, now);
            switch (status) {
                case "Pending" -> pending.add(q);
                case "Ongoing" -> ongoing.add(q);
                case "Submitted" -> submitted.add(q);
                case "Completed" -> completed.add(q);
            }
        }
        var activeAndUpcoming = Stream.concat(ongoing.stream(), pending.stream()).sorted(Comparator.comparing(Quiz::getStartDateTime)).toList();
        var past = Stream.concat(submitted.stream(), completed.stream()).sorted(Comparator.comparing(Quiz::getStartDateTime).reversed()).toList();
        populateQuizContainer(activeAndUpcoming, activeQuizzesContainer, attempts);
        populateQuizContainer(past, pastQuizzesContainer, attempts);
    }

    private void populateQuizContainer(List<Quiz> quizzes, VBox container, List<QuizAttempt> attempts) {
        container.getChildren().clear();
        if (quizzes.isEmpty()) {
            container.getChildren().add(new Label("No quizzes available in this category."));
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        for (Quiz q : quizzes) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("student-quiz-list-item.fxml"));
                Node card = loader.load();

                Label title = (Label) card.lookup("#quizTitleLabel"), course = (Label) card.lookup("#courseCodeLabel"), details = (Label) card.lookup("#detailsLabel"),
                        attendance = (Label) card.lookup("#attendanceLabel"), statusLabel = (Label) card.lookup("#statusLabel");
                Button actionBtn = (Button) card.lookup("#actionButton");

                title.setText(q.getTitle());
                course.setText("Course: " + q.getCourseCode());
                details.setText("Starts: " + q.getStartDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")) + " | Duration: " + q.getDurationMinutes() + " mins");

                boolean hasAttempt = attempts.stream().anyMatch(a -> a.getQuizId().equals(q.getQuizId()) && a.getStudentEmail().equals(loggedInStudent.email));
                String status = getQuizStatus(q, hasAttempt, now);
                statusLabel.setText(status);

                if (!"Pending".equals(status)) {
                    attendance.setVisible(true);
                    attendance.setText(hasAttempt ? "Attended" : "Not Attended");
                    attendance.setStyle(hasAttempt ? "-fx-text-fill:#27ae60;" : "-fx-text-fill:#e74c3c;");
                } else {
                    attendance.setVisible(false);
                }

                switch (status) {
                    case "Pending" -> { actionBtn.setText("Details"); actionBtn.setOnAction(e -> showDetails(q)); statusLabel.setStyle("-fx-background-color:#f39c12;-fx-text-fill:white;"); }
                    case "Ongoing" -> { actionBtn.setText("Start Quiz"); actionBtn.setDisable(!now.isAfter(q.getStartDateTime())); actionBtn.setOnAction(e -> startQuiz(q)); statusLabel.setStyle("-fx-background-color:#27ae60;-fx-text-fill:white;"); }
                    case "Submitted" -> { actionBtn.setText("Submitted"); actionBtn.setDisable(true); statusLabel.setStyle("-fx-background-color:#8e44ad;-fx-text-fill:white;"); }
                    case "Completed" -> { actionBtn.setText("View Result"); actionBtn.setOnAction(e -> showResult(q, hasAttempt)); statusLabel.setStyle("-fx-background-color:#95a5a6;-fx-text-fill:white;"); }
                }
                container.getChildren().add(card);
            } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private String getQuizStatus(Quiz q, boolean hasAttempt, LocalDateTime now) {
        LocalDateTime start = q.getStartDateTime(), end = start.plusMinutes(q.getDurationMinutes());
        if (now.isBefore(start)) return "Pending";
        return now.isBefore(end) ? (hasAttempt ? "Submitted" : "Ongoing") : "Completed";
    }

    private void showDetails(Quiz q) {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Quiz Details");
        dlg.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        VBox box = new VBox(8);
        box.setPadding(new Insets(20));
        box.getChildren().addAll(styledLabel("Title: " + q.getTitle(), 18, true), new Separator(), styledLabel("Course: " + q.getCourseCode(), 14, false),
                styledLabel("Department: " + q.getDepartment(), 14, false), styledLabel("Session: " + q.getSession(), 14, false), styledLabel("Total Marks: " + q.getTotalMarks(), 14, false));
        dlg.getDialogPane().setContent(box);
        dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.showAndWait();
    }

    private void startQuiz(Quiz q) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("take-quiz.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            TakeQuizController ctl = loader.getController();
            ctl.initData(q, loggedInStudent);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            refreshQuizList();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void showResult(Quiz q, boolean hasAttempt) {
        if (!hasAttempt) {
            new Alert(Alert.AlertType.WARNING, "You did not attend this quiz.", ButtonType.OK).showAndWait();
            return;
        }

        loadAttempts().stream()
                .filter(a -> a.getQuizId().equals(q.getQuizId()) && a.getStudentEmail().equals(loggedInStudent.email))
                .findFirst()
                .ifPresent(attempt -> {
                    Dialog<Void> dialog = new Dialog<>();
                    dialog.setTitle("Detailed Quiz Review");
                    dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
                    dialog.getDialogPane().setMinWidth(900);

                    BorderPane root = new BorderPane();
                    root.setPadding(new Insets(10));
                    root.setStyle("-fx-background-color: #F8F9FA;");

                    VBox headerVBox = createHeaderBox(q);
                    root.setTop(headerVBox);
                    BorderPane.setMargin(headerVBox, new Insets(0, 0, 10, 0));

                    HBox mainContent = new HBox(15);

                    ScrollPane leftScrollPane = createLeftPanel(q);
                    HBox.setHgrow(leftScrollPane, Priority.ALWAYS);

                    ScrollPane rightScrollPane = createRightPanel(q, attempt);
                    rightScrollPane.setMinWidth(300);

                    leftScrollPane.vvalueProperty().bindBidirectional(rightScrollPane.vvalueProperty());

                    mainContent.getChildren().addAll(leftScrollPane, rightScrollPane);
                    root.setCenter(mainContent);

                    Object[] stats = calculateStats(q, attempt);
                    GridPane summaryGrid = createSummaryGrid((int) stats[0], (int) stats[1], (int) stats[2], (double) stats[3], q.getTotalMarks());
                    root.setBottom(summaryGrid);
                    BorderPane.setMargin(summaryGrid, new Insets(10, 0, 0, 0));

                    dialog.getDialogPane().setContent(root);
                    dialog.initModality(Modality.APPLICATION_MODAL);
                    dialog.showAndWait();
                });
    }

    private ScrollPane createLeftPanel(Quiz q) {
        VBox container = new VBox(15);
        container.setPadding(new Insets(10));
        container.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8;");

        container.getChildren().add(styledLabel("Full Question Paper", 18, true));
        container.getChildren().add(new Separator());

        List<Question> questions = q.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            Question qu = questions.get(i);
            VBox questionCard = new VBox(10);
            questionCard.getChildren().add(styledLabel("Q" + (i + 1) + ": " + qu.getQuestionText(), 16, true));

            VBox optionsVBox = new VBox(8);
            for (int j = 0; j < qu.getOptions().size(); j++) {
                Label optionLabel = styledLabel(qu.getOptions().get(j), 14, false);
                if (j == qu.getCorrectAnswerIndex()) {
                    optionLabel.setStyle("-fx-background-color: #D4EDDA; -fx-text-fill: #155724; -fx-padding: 5; -fx-background-radius: 5;");
                }
                optionsVBox.getChildren().add(optionLabel);
            }
            questionCard.getChildren().add(optionsVBox);
            container.getChildren().add(questionCard);
        }
        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private ScrollPane createRightPanel(Quiz q, QuizAttempt attempt) {
        VBox container = new VBox(15);
        container.setPadding(new Insets(10));
        container.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8;");

        container.getChildren().add(styledLabel("Your Answers", 18, true));
        container.getChildren().add(new Separator());

        List<Question> questions = q.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            Question qu = questions.get(i);
            int studentAnsIdx = attempt.getAnswers().getOrDefault(qu.getId(), -1);
            boolean isCorrect = studentAnsIdx == qu.getCorrectAnswerIndex();

            HBox answerRow = new HBox(10);
            answerRow.setAlignment(Pos.CENTER_LEFT);

            Label qNum = styledLabel("Q" + (i + 1) + ":", 14, true);
            Label ansText;
            Label statusIcon = new Label();

            if (studentAnsIdx == -1) {
                ansText = styledLabel("Not Answered", 14, false);
                ansText.setTextFill(Color.GRAY);
            } else {
                ansText = styledLabel(qu.getOptions().get(studentAnsIdx), 14, false);
                if (isCorrect) {
                    statusIcon.setText("✔");
                    statusIcon.setTextFill(Color.GREEN);
                } else {
                    statusIcon.setText("✘");
                    statusIcon.setTextFill(Color.RED);
                }
            }
            statusIcon.setFont(Font.font("System", FontWeight.BOLD, 16));
            answerRow.getChildren().addAll(qNum, ansText, statusIcon);
            container.getChildren().add(answerRow);
        }
        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private Object[] calculateStats(Quiz q, QuizAttempt attempt) {
        int correct = 0, wrong = 0, unanswered = 0;
        double score = 0.0;
        for (Question qu : q.getQuestions()) {
            int studentAnsIdx = attempt.getAnswers().getOrDefault(qu.getId(), -1);
            if (studentAnsIdx == -1) {
                unanswered++;
            } else if (studentAnsIdx == qu.getCorrectAnswerIndex()) {
                correct++;
                score += qu.getMarks();
            } else {
                wrong++;
            }
        }
        return new Object[]{correct, wrong, unanswered, score};
    }

    private VBox createHeaderBox(Quiz q) {
        VBox headerVBox = new VBox(10);
        headerVBox.setPadding(new Insets(15));
        headerVBox.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DEE2E6; -fx-border-radius: 8;");

        Label titleLabel = styledLabel(q.getTitle(), 20, true);
        titleLabel.setTextFill(Color.web("#2c3e50"));

        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(30);
        detailsGrid.setVgap(8);

        // Column 1
        detailsGrid.add(styledLabel("Course Code:", 14, true), 0, 0);
        detailsGrid.add(styledLabel(q.getCourseCode(), 14, false), 1, 0);

        detailsGrid.add(styledLabel("Total Marks:", 14, true), 0, 1);
        detailsGrid.add(styledLabel(String.format("%.2f", q.getTotalMarks()), 14, false), 1, 1);

        // Column 2
        detailsGrid.add(styledLabel("Start Date:", 14, true), 2, 0);
        detailsGrid.add(styledLabel(q.getStartDateTime().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")), 14, false), 3, 0);

        detailsGrid.add(styledLabel("Duration:", 14, true), 2, 1);
        detailsGrid.add(styledLabel(q.getDurationMinutes() + " minutes", 14, false), 3, 1);

        headerVBox.getChildren().addAll(titleLabel, new Separator(Orientation.HORIZONTAL), detailsGrid);
        return headerVBox;
    }

    private GridPane createSummaryGrid(int correct, int wrong, int unanswered, double score, double totalMarks) {
        GridPane summaryGrid = new GridPane();
        summaryGrid.setHgap(20);
        summaryGrid.setPadding(new Insets(10));
        summaryGrid.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: #DEE2E6; -fx-border-radius: 8;");
        summaryGrid.add(styledLabel("Correct:", 14, true), 0, 0);
        summaryGrid.add(styledLabel(String.valueOf(correct), 14, false), 1, 0);
        summaryGrid.add(styledLabel("Wrong:", 14, true), 2, 0);
        summaryGrid.add(styledLabel(String.valueOf(wrong), 14, false), 3, 0);
        summaryGrid.add(styledLabel("Unanswered:", 14, true), 4, 0);
        summaryGrid.add(styledLabel(String.valueOf(unanswered), 14, false), 5, 0);
        summaryGrid.add(styledLabel("Total Score:", 16, true), 6, 0);
        summaryGrid.add(styledLabel(String.format("%.2f / %.2f", score, totalMarks), 16, true), 7, 0);
        return summaryGrid;
    }

    private Label styledLabel(String text, int size, boolean bold) {
        Label lbl = new Label(text);
        lbl.setStyle(String.format("-fx-font-size:%dpx; %s", size, bold ? "-fx-font-weight:bold;" : ""));
        lbl.setWrapText(true);
        return lbl;
    }

    @SuppressWarnings("unchecked")
    private List<QuizAttempt> loadAttempts() {
        File f = new File("quiz_attempts.json");
        if (!f.exists()) return Collections.emptyList();
        try (FileReader r = new FileReader(f)) {
            Type t = new TypeToken<ArrayList<QuizAttempt>>() {}.getType();
            return Optional.ofNullable((List<QuizAttempt>) gson.fromJson(r, t)).orElse(new ArrayList<>());
        } catch (IOException | JsonSyntaxException e) { e.printStackTrace(); return Collections.emptyList(); }
    }

    @SuppressWarnings("unchecked")
    private List<Quiz> readAllQuizzesFromFile() {
        File f = new File("quizzes.json");
        if (!f.exists()) return Collections.emptyList();
        try (FileReader r = new FileReader(f)) {
            Type t = new TypeToken<ArrayList<Quiz>>() {}.getType();
            return Optional.ofNullable((List<Quiz>) gson.fromJson(r, t)).orElse(new ArrayList<>());
        } catch (IOException | JsonSyntaxException e) { e.printStackTrace(); return Collections.emptyList(); }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(QuizApp.class.getResource("login.fxml"));
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Login");
            stage.centerOnScreen();
        } catch (IOException ex) { ex.printStackTrace(); }
    }

    public static class User {
        public String email, name, department, session, studentId, imagePath;
        User(String[] u) {
            this.email = u[0]; this.name = u[2]; this.department = u[3];
            this.session = u[6]; this.studentId = u[5]; this.imagePath = u[7];
        }
    }
}
