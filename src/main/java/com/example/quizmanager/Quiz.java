package com.example.quizmanager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Quiz {
    private String quizId;
    private String title;
    private String courseCode;
    private String department;
    private String session;
    private LocalDateTime startDateTime;
    private int durationMinutes;
    private double totalMarks;
    private String creatorEmail;
    private List<Question> questions;

    public Quiz() {}

    public Quiz(String title, String courseCode, String department, String session, LocalDateTime startDateTime, int durationMinutes, String creatorEmail, List<Question> questions) {
        this.quizId = UUID.randomUUID().toString();
        this.title = title;
        this.courseCode = courseCode;
        this.department = department;
        this.session = session;
        this.startDateTime = startDateTime;
        this.durationMinutes = durationMinutes;
        this.creatorEmail = creatorEmail;
        this.questions = questions;
        this.recalculateTotalMarks();
    }

    // --- Getters ---
    public String getQuizId() { return quizId; }
    public String getTitle() { return title; }
    public String getCourseCode() { return courseCode; }
    public String getDepartment() { return department; }
    public String getSession() { return session; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getTotalMarks() { return totalMarks; }
    public String getCreatorEmail() { return creatorEmail; }
    public List<Question> getQuestions() { return questions; }

    // --- Setters for Editing ---
    public void setTitle(String title) { this.title = title; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    public void setDepartment(String department) { this.department = department; }
    public void setSession(String session) { this.session = session; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public void setQuestions(List<Question> questions) {
        this.questions = questions;
        this.recalculateTotalMarks(); // প্রশ্ন পরিবর্তন হলে মোট মার্কস আবার গণনা করা
    }

    // Helper method to recalculate marks
    public void recalculateTotalMarks() {
        if (this.questions != null) {
            this.totalMarks = this.questions.stream().mapToDouble(Question::getMarks).sum();
        } else {
            this.totalMarks = 0;
        }
    }
}
