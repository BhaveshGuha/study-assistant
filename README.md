# AI-Powered MCQ & Study Assistant

A modular Java CLI application that turns pasted study notes or `.txt` files into concise summaries and interactive multiple-choice quizzes using the Gemini API (`gemini-3.5-flash-lite`), then persists completed quiz sessions in MySQL via JDBC.

## Features

- **Dual notes input:** Paste notes directly in the console (terminated by a blank line or `END`) or load UTF-8 study notes from a `.txt` file.
- **Structured AI output:** Calls Gemini's `generateContent` endpoint with JSON output enforcement (`responseMimeType: "application/json"`) and system instructions grounded in the user's notes.
- **Defensive JSON parsing:** Validates and maps model responses into Java models (`StudyResult`, `Quiz`, `Question`) with `Gson`.
- **Interactive CLI quiz engine:** Runs questions `1`–`10`, validates `A`/`B`/`C`/`D` answers, displays explanations, and computes percentage scores.
- **MySQL session history:** Persists topic, summary, score, total questions, and timestamp into `study_assistant.quiz_sessions` using `PreparedStatement` and `try-with-resources`.
- **Secret-safe configuration:** Loads credentials from `config.properties` (ignored by Git) with environment variable fallback.

## Tech Stack

- **Language & Build:** Java 17/21, Maven (`pom.xml`)
- **AI Integration:** Google Gemini API (`gemini-3.5-flash-lite`), Java `HttpClient`
- **JSON:** Gson
- **Database:** MySQL, MySQL Connector/J (JDBC)
- **Tooling:** IntelliJ IDEA, MySQL Workbench, Git/GitHub

## Project Structure

```text
AI-Powered MCQ and Study_Assistant/
├── src/main/java/com/studyassistant/
│   ├── Main.java
│   ├── ConfigLoader.java
│   ├── model/
│   │   ├── Question.java
│   │   ├── Quiz.java
│   │   └── StudyResult.java
│   ├── service/
│   │   ├── GeminiService.java
│   │   └── QuizEngine.java
│   ├── db/
│   │   ├── DatabaseConnection.java
│   │   └── QuizRepository.java
│   └── util/
│       └── JsonParserUtil.java
├── config.properties.example
├── config.properties          # Local only (gitignored)
├── .gitignore
└── pom.xml
