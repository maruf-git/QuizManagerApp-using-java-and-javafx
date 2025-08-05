package com.example.quizmanager;

import java.util.Map;

public class QuizAttempt {
    private String attemptId;
    private String quizId;
    private String studentEmail;
    private Map<String, Integer> answers;

    // নতুন কনস্ট্রাক্টর
    public QuizAttempt(String attemptId, String quizId, String studentEmail, Map<String, Integer> answers) {
        this.attemptId = attemptId;
        this.quizId = quizId;
        this.studentEmail = studentEmail;
        this.answers = answers;
    }

    // empty constructor for Gson
    public QuizAttempt() {}

    // Getters
    public String getAttemptId() { return attemptId; }
    public String getQuizId() { return quizId; }
    public String getStudentEmail() { return studentEmail; }
    public Map<String, Integer> getAnswers() { return answers; }
}
