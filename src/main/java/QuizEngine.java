package com.studyassistant.service;

import com.studyassistant.model.Question;
import com.studyassistant.model.Quiz;
import com.studyassistant.model.StudyResult;
import com.studyassistant.util.JsonParserUtil;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class QuizEngine {
    private static final Set<String> VALID_CHOICES = Set.of("A", "B", "C", "D");

    private final GeminiService geminiService;

    public QuizEngine(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public Quiz runSession(String topic, String studyNotes, int questionCount, Scanner scanner)
            throws IOException, InterruptedException {
        System.out.println("\nGenerating summary and " + questionCount + " MCQs via Gemini...");
        String rawJson = geminiService.generateStudyJson(studyNotes, questionCount);
        StudyResult result = JsonParserUtil.parseStudyResult(rawJson);

        System.out.println("\n=== Study Summary (" + topic + ") ===");
        System.out.println(result.getSummary());

        List<Question> questions = result.getQuestions();
        Quiz quiz = new Quiz(topic, result.getSummary(), questions);

        System.out.println("\n=== Interactive Quiz ===");
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            System.out.println("\nQ" + (i + 1) + ". " + q.getQuestion());

            Map<String, String> options = q.getOptions();
            for (String key : List.of("A", "B", "C", "D")) {
                System.out.println("  " + key + ") " + options.get(key));
            }

            String answer = promptAnswer(scanner);
            String expected = q.getCorrectAnswer().trim().toUpperCase();

            if (answer.equals(expected)) {
                quiz.incrementScore();
                System.out.println("Correct!");
            } else {
                System.out.println("Incorrect. Correct answer: " + expected);
            }
            if (q.getExplanation() != null && !q.getExplanation().isBlank()) {
                System.out.println("Explanation: " + q.getExplanation());
            }
        }

        double pct = quiz.getTotalQuestions() == 0
                ? 0.0
                : (quiz.getScore() * 100.0) / quiz.getTotalQuestions();
        System.out.printf("%nFinal Score: %d/%d (%.1f%%)%n",
                quiz.getScore(), quiz.getTotalQuestions(), pct);

        return quiz;
    }

    private String promptAnswer(Scanner scanner) {
        while (true) {
            System.out.print("Your answer (A/B/C/D): ");
            if (!scanner.hasNextLine()) {
                return "A";
            }
            String input = scanner.nextLine().trim().toUpperCase();
            if (VALID_CHOICES.contains(input)) {
                return input;
            }
            System.out.println("Invalid choice. Please enter A, B, C, or D.");
        }
    }
}