package com.studyassistant.db;

import com.studyassistant.model.Quiz;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class QuizRepository {
    private final DatabaseConnection db;

    public QuizRepository(DatabaseConnection db) {
        this.db = db;
    }

    public void saveSession(Quiz quiz) throws SQLException {
        String sql = """
            INSERT INTO quiz_sessions (topic, summary, score, total_questions)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, quiz.getTopic());
            stmt.setString(2, quiz.getSummary());
            stmt.setInt(3, quiz.getScore());
            stmt.setInt(4, quiz.getTotalQuestions());
            stmt.executeUpdate();
        }
    }

    public void printRecentSessions(int limit) throws SQLException {
        String sql = """
            SELECT id, topic, score, total_questions, created_at
            FROM quiz_sessions
            ORDER BY created_at DESC
            LIMIT ?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                System.out.println("\n=== Recent Quiz History ===");
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("#%d | %s | %d/%d | %s%n",
                            rs.getInt("id"),
                            rs.getString("topic"),
                            rs.getInt("score"),
                            rs.getInt("total_questions"),
                            rs.getTimestamp("created_at"));
                }
                if (!any) {
                    System.out.println("No quiz sessions saved yet.");
                }
            }
        }
    }
}