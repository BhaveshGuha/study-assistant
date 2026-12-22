package com.studyassistant;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) {
        ConfigLoader config = new ConfigLoader();
        GeminiService geminiService = new GeminiService(config);
        QuizEngine quizEngine = new QuizEngine(geminiService);
        QuizRepository quizRepository = new QuizRepository(new DatabaseConnection(config));

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            while (true) {
                System.out.println("\n=== AI-Powered MCQ & Study Assistant ===");
                System.out.println("1. Paste study notes & start quiz");
                System.out.println("2. Load study notes from a text file");
                System.out.println("3. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                if ("3".equals(choice)) {
                    System.out.println("Goodbye.");
                    break;
                }
                if (!"1".equals(choice) && !"2".equals(choice)) {
                    System.out.println("Please enter 1, 2, or 3.");
                    continue;
                }

                System.out.print("Topic name: ");
                String topic = scanner.nextLine().trim();
                if (topic.isEmpty()) {
                    topic = "General Notes";
                }

                String notes = "1".equals(choice)
                        ? readMultilineNotes(scanner)
                        : readNotesFromFile(scanner);

                if (notes == null || notes.isBlank()) {
                    System.out.println("No study notes provided. Returning to menu.");
                    continue;
                }

                int count = promptQuestionCount(scanner);

                try {
                    Quiz completedQuiz = quizEngine.runSession(topic, notes, count, scanner);
                    quizRepository.saveSession(completedQuiz);
                    System.out.println("Session saved to MySQL!");
                } catch (SQLException e) {
                    System.out.println("Could not save to DB: " + e.getMessage());
                    e.printStackTrace();
                } catch (Exception e) {
                    System.out.println("Session failed: " + e.getClass().getSimpleName());
                    e.printStackTrace();
                }
            }
        }
    }

    private static String readMultilineNotes(Scanner scanner) {
        System.out.println("Paste your notes. Enter a blank line (or END) to finish:");
        StringBuilder sb = new StringBuilder();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank() || "END".equalsIgnoreCase(line.trim())) {
                break;
            }
            sb.append(line).append('\n');
        }
        return sb.toString().trim();
    }

    private static String readNotesFromFile(Scanner scanner) {
        System.out.print("Path to .txt file: ");
        String rawPath = scanner.nextLine().trim();
        if (rawPath.isEmpty()) {
            return "";
        }
        Path path = Path.of(rawPath);
        if (!Files.isRegularFile(path)) {
            System.out.println("File not found: " + path.toAbsolutePath());
            return "";
        }
        try {
            return Files.readString(path, StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
            return "";
        }
    }

    private static int promptQuestionCount(Scanner scanner) {
        while (true) {
            System.out.print("Number of MCQs (1-10): ");
            String line = scanner.nextLine().trim();
            try {
                int count = Integer.parseInt(line);
                if (count >= 1 && count <= 10) {
                    return count;
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt below
            }
            System.out.println("Enter a valid integer between 1 and 10.");
        }
    }
}