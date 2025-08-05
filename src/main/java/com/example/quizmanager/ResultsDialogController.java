package com.example.quizmanager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ResultsDialogController {

    @FXML private Label quizTitleLabel, quizDetailsLabel, totalMarksLabel, participationLabel;
    @FXML private TableView<StudentResult> resultsTableView;
    @FXML private TableColumn<StudentResult, String> studentIdColumn;
    @FXML private TableColumn<StudentResult, String> nameColumn;
    @FXML private TableColumn<StudentResult, Integer> correctColumn;
    @FXML private TableColumn<StudentResult, Integer> wrongColumn;
    @FXML private TableColumn<StudentResult, Integer> notAnsweredColumn;
    @FXML private TableColumn<StudentResult, Double> markColumn;
    @FXML private TableColumn<StudentResult, String> percentageColumn;

    private Quiz currentQuiz;
    private List<StudentResult> studentResults;
    private final Gson gson = new Gson();

    public void initialize() {
        studentIdColumn.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        correctColumn.setCellValueFactory(new PropertyValueFactory<>("correctCount"));
        wrongColumn.setCellValueFactory(new PropertyValueFactory<>("wrongCount"));
        notAnsweredColumn.setCellValueFactory(new PropertyValueFactory<>("notAnsweredCount"));
        markColumn.setCellValueFactory(new PropertyValueFactory<>("mark"));
        percentageColumn.setCellValueFactory(new PropertyValueFactory<>("percentage"));
    }

    public void loadResults(Quiz quiz) {
        this.currentQuiz = quiz;
        quizTitleLabel.setText("Quiz Title: " + quiz.getTitle());
        quizDetailsLabel.setText("Course: " + quiz.getCourseCode() + " | Dept: " + quiz.getDepartment() + " | Session: " + quiz.getSession());
        totalMarksLabel.setText("Total Marks: " + String.format("%.2f", quiz.getTotalMarks()));
        this.studentResults = calculateResults();
        participationLabel.setText("Total Participants: " + studentResults.size());
        resultsTableView.setItems(FXCollections.observableArrayList(studentResults));
    }

    private List<StudentResult> calculateResults() {
        List<QuizAttempt> allAttempts = loadQuizAttempts();
        Map<String, User> allUsers = loadUsers();
        List<QuizAttempt> relevantAttempts = allAttempts.stream()
                .filter(attempt -> attempt.getQuizId().equals(currentQuiz.getQuizId()))
                .toList();
        List<StudentResult> results = new ArrayList<>();
        for (QuizAttempt attempt : relevantAttempts) {
            int correct = 0, wrong = 0;
            double totalMarkObtained = 0;
            for (Question question : currentQuiz.getQuestions()) {
                Integer studentAnswerIndex = attempt.getAnswers().get(question.getId());
                if (studentAnswerIndex != null) {
                    if (studentAnswerIndex.equals(question.getCorrectAnswerIndex())) {
                        correct++;
                        totalMarkObtained += question.getMarks();
                    } else {
                        wrong++;
                    }
                }
            }
            int notAnswered = currentQuiz.getQuestions().size() - (correct + wrong);
            double percentage = (currentQuiz.getTotalMarks() > 0) ? (totalMarkObtained / currentQuiz.getTotalMarks()) * 100 : 0;
            User student = allUsers.get(attempt.getStudentEmail());
            if (student != null) {
                results.add(new StudentResult(student.getStudentId(), student.getName(), correct, wrong, notAnswered, totalMarkObtained, String.format("%.2f%%", percentage)));
            }
        }
        return results;
    }

    private List<QuizAttempt> loadQuizAttempts() {
        File attemptsFile = new File("quiz_attempts.json");
        if (!attemptsFile.exists()) return new ArrayList<>();
        try (FileReader reader = new FileReader(attemptsFile)) {
            Type type = new TypeToken<ArrayList<QuizAttempt>>() {}.getType();
            return gson.fromJson(reader, type);
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    private Map<String, User> loadUsers() {
        Map<String, User> userMap = new java.util.HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("users.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 7) {
                    userMap.put(parts[0], new User(parts[2], parts[5]));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return userMap;
    }

    @FXML
    void handleDownloadResult() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Result PDF");
        fileChooser.setInitialFileName(currentQuiz.getTitle().replace(" ", "_") + "_Results.pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File file = fileChooser.showSaveDialog(resultsTableView.getScene().getWindow());
        if (file != null) {
            try {
                createPdfWithHeader(file.getAbsolutePath());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * এই মেথডটি লোগো এবং বিশ্ববিদ্যালয়র নামসহ একটি PDF তৈরি করে।
     * @param dest ফাইলের পাথ
     * @throws IOException ফাইল তৈরি করতে সমস্যা হলে
     */
    private void createPdfWithHeader(String dest) throws IOException {
        PdfWriter writer = new PdfWriter(dest);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4.rotate()); // Landscape মোড
        document.setMargins(36, 36, 36, 36);

        // --- হেডার যোগ করা ---
        document.add(createHeaderTable());
        document.add(new Paragraph("\n"));

        // --- কুইজের তথ্য যোগ করা ---
        document.add(new Paragraph(currentQuiz.getTitle()).setBold().setFontSize(20).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph("Course: " + currentQuiz.getCourseCode()).setTextAlignment(TextAlignment.CENTER));
        document.add(new Paragraph("\n"));

        // --- ফলাফলের টেবিল তৈরি করা ---
        Table table = new Table(UnitValue.createPercentArray(new float[]{2, 3, 1.5f, 1.5f, 2, 1.5f, 2}));
        table.setWidth(UnitValue.createPercentValue(100));

        // টেবিলের হেডার
        table.addHeaderCell(new Cell().add(new Paragraph("Student ID").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Name").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Correct").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Wrong").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Not Answered").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Mark").setBold()));
        table.addHeaderCell(new Cell().add(new Paragraph("Percentage").setBold()));

        // টেবিলের ডেটা
        for (StudentResult result : studentResults) {
            table.addCell(result.getStudentId());
            table.addCell(result.getName());
            table.addCell(String.valueOf(result.getCorrectCount()));
            table.addCell(String.valueOf(result.getWrongCount()));
            table.addCell(String.valueOf(result.getNotAnsweredCount()));
            table.addCell(String.format("%.2f", result.getMark()));
            table.addCell(result.getPercentage());
        }

        document.add(table);
        document.close();
    }

    /**
     * এই Helper মেথডটি বিশ্ববিদ্যালয়ের লোগো, নাম এবং তারিখসহ হেডার টেবিল তৈরি করে।
     * @return একটি Table অবজেক্ট
     * @throws IOException যদি লোগো ফাইল খুঁজে না পাওয়া যায়
     */
    private Table createHeaderTable() throws IOException {
        Table table = new Table(UnitValue.createPercentArray(new float[]{1, 4}));
        table.setWidth(UnitValue.createPercentValue(100));

        // লোগো লোড করা
        URL logoUrl = getClass().getResource("/hstu.png");
        if (logoUrl == null) throw new IOException("Logo file not found in resources: /hstu.png");
        Image logo = new Image(ImageDataFactory.create(logoUrl)).setHeight(60);
        table.addCell(new Cell().add(logo).setBorder(null));

        // বিশ্ববিদ্যালয়ের নাম ও তারিখ
        Paragraph headerText = new Paragraph()
                .setTextAlignment(TextAlignment.RIGHT)
                .add(new Text("Hajee Mohammad Danesh Science & Technology University, DInajpur-5200").setBold().setFontSize(14))
                .add("\n")
                .add(new Text("Quiz Result Report").setFontSize(11))
                .add("\n\n")
                .add(new Text("Generated on: " + new SimpleDateFormat("dd MMMM, yyyy hh:mm a").format(new Date())).setFontSize(9).setItalic());
        table.addCell(new Cell().add(headerText).setBorder(null));

        return table;
    }

    @FXML
    void handleClose() {
        ((Stage) resultsTableView.getScene().getWindow()).close();
    }

    // --- Inner classes for data models ---
    private static class User {
        private final String name;
        private final String studentId;
        public User(String name, String studentId) { this.name = name; this.studentId = studentId; }
        public String getName() { return name; }
        public String getStudentId() { return studentId; }
    }

    public static class StudentResult {
        private final String studentId, name, percentage;
        private final int correctCount, wrongCount, notAnsweredCount;
        private final double mark;

        public StudentResult(String studentId, String name, int correct, int wrong, int notAnswered, double mark, String percentage) {
            this.studentId = studentId;
            this.name = name;
            this.correctCount = correct;
            this.wrongCount = wrong;
            this.notAnsweredCount = notAnswered;
            this.mark = mark;
            this.percentage = percentage;
        }

        // Getters
        public String getStudentId() { return studentId; }
        public String getName() { return name; }
        public int getCorrectCount() { return correctCount; }
        public int getWrongCount() { return wrongCount; }
        public int getNotAnsweredCount() { return notAnsweredCount; }
        public double getMark() { return mark; }
        public String getPercentage() { return percentage; }
    }
}
