package com.example.quizmanager;

import java.util.List;
import java.util.UUID;

public class Question {
    private String id;
    private String questionText;
    private List<String> options;
    private int correctAnswerIndex;
    private double marks;

    // Gson এর জন্য একটি খালি কনস্ট্রাক্টর
    public Question() {}

    public Question(String questionText, List<String> options, int correctAnswerIndex, double marks) {
        this.id = UUID.randomUUID().toString(); // প্রতিটি প্রশ্নের জন্য ইউনিক আইডি
        this.questionText = questionText;
        this.options = options;
        this.correctAnswerIndex = correctAnswerIndex;
        this.marks = marks;
    }

    // Getters
    public String getId() { return id; }
    public String getQuestionText() { return questionText; }
    public List<String> getOptions() { return options; }
    public int getCorrectAnswerIndex() { return correctAnswerIndex; }
    public double getMarks() { return marks; }
}
