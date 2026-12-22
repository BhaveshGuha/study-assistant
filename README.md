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
```
## Prerequisites
- JDK 17 or 21
- Maven (or IntelliJ IDEA's bundled Maven support)
- MySQL Server 8.x running locally (and MySQL Workbench optional)
- A Gemini API key from Google AI Studio

## Setup
1. Database Setup
Run the following SQL in MySQL Workbench or the mysql CLI:

```
CREATE DATABASE IF NOT EXISTS study_assistant;
USE study_assistant;

CREATE TABLE IF NOT EXISTS quiz_sessions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    topic VARCHAR(150) NOT NULL,
    summary TEXT NOT NULL,
    score INT NOT NULL,
    total_questions INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```
2. Configuration
Copy config.properties.example to config.properties in the project root (do not commit config.properties):

```
gemini.api.key=YOUR_GEMINI_API_KEY
gemini.model=gemini-3.5-flash-lite
db.url=jdbc:mysql://localhost:3306/study_assistant
db.user=root
db.password=YOUR_MYSQL_PASSWORD
```
Alternatively, provide GEMINI_API_KEY via environment variables or your IDE run configuration.

3. Build & Run
Using Maven:
```
mvn clean compile
mvn exec:java -Dexec.mainClass="com.studyassistant.Main"
```
Or run com.studyassistant.Main directly from IntelliJ IDEA with the working directory set to the project root.

## Usage
1. Choose 1 to paste study notes or 2 to pass a path to a .txt file (for example, Notes.txt).
2. Enter a topic name and choose how many MCQs to generate (1–10).
3. Answer each question (A, B, C, or D) to view explanations and your final score.
4. Confirm the session is saved to study_assistant.quiz_sessions.

## Verification Queries
```
SELECT id, topic, score, total_questions, created_at
FROM study_assistant.quiz_sessions
ORDER BY created_at DESC;
```
