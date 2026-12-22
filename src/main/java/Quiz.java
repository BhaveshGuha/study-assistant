package com.studyassistant.model;

import java.util.List;

public class Quiz {
    private final String topic;
    private final String summary;
    private final List<Question> questions;
    private int score;

    public Quiz(String topic, String summary, List<Question> questions) {
        this.topic = topic;
        this.summary = summary;
        this.questions = questions;
        this.score = 0;
    }

    public String getTopic() {
        return topic;
    }

    public String getSummary() {
        return summary;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public int getScore() {
        return score;
    }

    public void incrementScore() {
        this.score++;
    }

    public int getTotalQuestions() {
        return questions.size();
    }
}