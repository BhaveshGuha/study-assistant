package com.studyassistant.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.studyassistant.util.ConfigLoader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GeminiService {
    private static final String ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final ConfigLoader config;
    private final HttpClient httpClient;

    public GeminiService(ConfigLoader config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
    }

    public String generateStudyJson(String studyNotes, int questionCount)
            throws IOException, InterruptedException {
        String apiKey = config.getApiKey();
        String model = config.getModel();
        String url = String.format(ENDPOINT_TEMPLATE, model);

        String systemPrompt = """
            You are a study assistant. Rely only on the provided study notes.
            Return ONLY valid JSON matching this exact schema:
            {
              "summary": "2-4 sentence concise summary",
              "questions": [
                {
                  "question": "string",
                  "options": {"A": "string", "B": "string", "C": "string", "D": "string"},
                  "correctAnswer": "A|B|C|D",
                  "explanation": "brief explanation"
                }
              ]
            }
            """;

        String userPrompt = "Generate " + questionCount
                + " MCQs and a summary from these notes:\n\n" + studyNotes;

        JsonObject systemPart = new JsonObject();
        systemPart.addProperty("text", systemPrompt);
        JsonArray systemParts = new JsonArray();
        systemParts.add(systemPart);
        JsonObject systemInstruction = new JsonObject();
        systemInstruction.add("parts", systemParts);

        JsonObject userPart = new JsonObject();
        userPart.addProperty("text", userPrompt);
        JsonArray userParts = new JsonArray();
        userParts.add(userPart);
        JsonObject content = new JsonObject();
        content.add("parts", userParts);
        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("responseMimeType", "application/json");

        JsonObject payload = new JsonObject();
        payload.add("system_instruction", systemInstruction);
        payload.add("contents", contents);
        payload.add("generationConfig", generationConfig);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .timeout(Duration.ofSeconds(45))
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IOException("Gemini API error (HTTP " + response.statusCode() + "): " + response.body());
        }

        JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
        return root.getAsJsonArray("candidates")
                .get(0).getAsJsonObject()
                .getAsJsonObject("content")
                .getAsJsonArray("parts")
                .get(0).getAsJsonObject()
                .get("text").getAsString();
    }
}