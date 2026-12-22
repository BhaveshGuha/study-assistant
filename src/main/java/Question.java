package com.studyassistant.model;

import java.util.Map;

public class Question {
    private String question;
    private Map<String, String> options;
    private String correctAnswer;
    private String explanation;

    public Question() {}

    public String getQuestion() {
        return question;
    }

    public Map<String, String> getOptions() {
        return options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public String getExplanation() {
        return explanation;
    }
}