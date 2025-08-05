package com.example.quizmanager;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class QuizDetailsDialogController {

    @FXML
    private Label quizTitleLabel;
    @FXML
    private VBox questionsContainer;

    /**
     * TeacherDashboardController থেকে Quiz অবজেক্টটি গ্রহণ করে UI পপুলেট করে।
     * @param quiz যে কুইজের ডিটেইলস দেখানো হবে।
     */
    public void loadQuizDetails(Quiz quiz) {
        if (quiz == null) return;

        quizTitleLabel.setText(quiz.getTitle() + " (Details)");
        questionsContainer.getChildren().clear();

        for (int i = 0; i < quiz.getQuestions().size(); i++) {
            Question question = quiz.getQuestions().get(i);

            VBox questionBox = new VBox(5);
            questionBox.setStyle("-fx-border-color: #dcdcdc; -fx-border-radius: 5; -fx-padding: 10px;");

            // প্রশ্ন এবং মার্কস
            Label questionTextLabel = new Label((i + 1) + ". " + question.getQuestionText() + " (" + question.getMarks() + " Marks)");
            questionTextLabel.setWrapText(true);
            questionTextLabel.setStyle("-fx-font-weight: bold;");

            questionBox.getChildren().add(questionTextLabel);

            // অপশনগুলো
            VBox optionsBox = new VBox(3);
            optionsBox.setPadding(new javafx.geometry.Insets(5, 0, 0, 15));

            for (int j = 0; j < question.getOptions().size(); j++) {
                String optionText = question.getOptions().get(j);
                Label optionLabel = new Label(((char) ('a' + j)) + ") " + optionText);

                // সঠিক উত্তরটি হাইলাইট করা
                if (j == question.getCorrectAnswerIndex()) {
                    optionLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #28a745;");
                }
                optionsBox.getChildren().add(optionLabel);
            }

            questionBox.getChildren().add(optionsBox);
            questionsContainer.getChildren().add(questionBox);
        }
    }

    /**
     * "Close" বাটনে ক্লিক করলে ডায়ালগ বক্সটি বন্ধ হয়ে যায়।
     */
    @FXML
    private void handleClose() {
        Stage stage = (Stage) quizTitleLabel.getScene().getWindow();
        stage.close();
    }
}
