package com.studyassistant.model;

import java.util.List;

public class StudyResult {
    private String summary;
    private List<Question> questions;

    public StudyResult() {}

    public String getSummary() {
        return summary;
    }

    public List<Question> getQuestions() {
        return questions;
    }
}