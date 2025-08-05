package com.example.quizmanager;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

/**
 * এই ক্লাসটি TableView-তে একজন ছাত্রের চূড়ান্ত ফলাফল দেখানোর জন্য ব্যবহৃত হয়।
 * JavaFX Properties (SimpleStringProperty, etc.) ব্যবহার করা হয়েছে যাতে TableView সহজে ডেটা বাইন্ড করতে পারে।
 */
public class StudentResult {
    private final SimpleStringProperty studentId;
    private final SimpleStringProperty name;
    private final SimpleIntegerProperty correctCount;
    private final SimpleIntegerProperty wrongCount;
    private final SimpleIntegerProperty notAnsweredCount;
    private final SimpleDoubleProperty mark;
    private final SimpleStringProperty percentage;

    public StudentResult(String studentId, String name, int correctCount, int wrongCount, int notAnsweredCount, double mark, String percentage) {
        this.studentId = new SimpleStringProperty(studentId);
        this.name = new SimpleStringProperty(name);
        this.correctCount = new SimpleIntegerProperty(correctCount);
        this.wrongCount = new SimpleIntegerProperty(wrongCount);
        this.notAnsweredCount = new SimpleIntegerProperty(notAnsweredCount);
        this.mark = new SimpleDoubleProperty(mark);
        this.percentage = new SimpleStringProperty(percentage);
    }

    // Getters for TableView columns
    public String getStudentId() { return studentId.get(); }
    public String getName() { return name.get(); }
    public int getCorrectCount() { return correctCount.get(); }
    public int getWrongCount() { return wrongCount.get(); }
    public int getNotAnsweredCount() { return notAnsweredCount.get(); }
    public double getMark() { return mark.get(); }
    public String getPercentage() { return percentage.get(); }
}
