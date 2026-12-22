package com.studyassistant.util;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.studyassistant.model.Question;
import com.studyassistant.model.StudyResult;

import java.util.Set;

public final class JsonParserUtil {
    private static final Gson GSON = new Gson();
    private static final Set<String> VALID_ANSWERS = Set.of("A", "B", "C", "D");

    private JsonParserUtil() {}

    public static StudyResult parseStudyResult(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Received empty JSON from Gemini API.");
        }

        // Strip accidental markdown fences if the model ever includes them
        String cleaned = json.trim();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst("^```(?:json)?\\s*", "")
                    .replaceFirst("\\s*```$", "");
        }

        StudyResult result;
        try {
            result = GSON.fromJson(cleaned, StudyResult.class);
        } catch (JsonSyntaxException e) {
            throw new IllegalArgumentException("Malformed JSON returned by Gemini API.", e);
        }

        if (result == null || result.getSummary() == null || result.getQuestions() == null
                || result.getQuestions().isEmpty()) {
            throw new IllegalArgumentException("Parsed study result is missing summary or questions.");
        }

        for (int i = 0; i < result.getQuestions().size(); i++) {
            Question q = result.getQuestions().get(i);
            if (q.getQuestion() == null || q.getQuestion().isBlank()) {
                throw new IllegalArgumentException("Question #" + (i + 1) + " is empty.");
            }
            if (q.getOptions() == null || !q.getOptions().keySet().containsAll(VALID_ANSWERS)) {
                throw new IllegalArgumentException("Question #" + (i + 1) + " is missing options A-D.");
            }
            String ans = q.getCorrectAnswer() == null ? "" : q.getCorrectAnswer().trim().toUpperCase();
            if (!VALID_ANSWERS.contains(ans)) {
                throw new IllegalArgumentException("Question #" + (i + 1) + " has invalid answer: " + ans);
            }
        }

        return result;
    }
}