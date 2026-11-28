# CCNA Study Hub (Android App)

A complete, production-quality, fully offline Android application built for passing the Cisco CCNA 200-301 exam. Targets CCNA v2.0 (live 3 Feb 2027) by default, with v1.1 (retired 2 Feb 2027) as a switchable profile.

## Features & Architecture
- **Tech Stack**: Kotlin, Jetpack Compose + Material 3 (Dark theme default, optional light), Single-Activity MVVM + StateFlow, Hilt (Dependency Injection), Room (SQLite), DataStore, Navigation-Compose, WorkManager, OkHttp (SSE streaming), kotlinx.serialization.
- **Offline-First**: Fully functional offline study companion (questions, flashcards, labs, CLI cheat sheet, subnetting drills). AI Tutor works optionally via local LLMs (Ollama / llama.cpp) or OpenAI-compatible endpoints.
- **Leitner Spaced Repetition**: Flashcard deck with boxes 1–6 and Leitner intervals (1, 2, 4, 8, 16, 32 days).
- **Readiness Algorithm**: Weighted domain mastery calculation based on syllabus progress and recent practice accuracy.
- **Subnetting & Tooling**: Subnetting generators with real-time validation, CLI cheat sheet with search, and v2.0 troubleshooting diagnostic output drills.
- **AI Tutor Integration**: SSE streaming chat with automatic `<think>` tag stripping, `/no_think` injection for Qwen3 models, and conversation context windowing (last 12 messages).

## Data Assets (`/assets`)
- `topics.json`: Exam domains and objectives for v1.1 and v2.0.
- `questions.json`: Practice & exam questions with multi-select (checkbox) and single-choice (radio) support, explanations, and blueprint tags.
- `flashcards.json`: Built-in Leitner flashcard deck.
- `commands.json`: Cisco IOS CLI command reference cheat sheet.
- `labs.json`: Hands-on lab tracker with verification commands.

## Build & Run Steps
1. Open the project in Android Studio (Arctic Fox or newer).
2. Ensure Android SDK 34/37 is installed.
3. Build and run the app on an Android emulator or physical device (minSdk 26).

## Assumptions & Design Notes
- **Local Date Logic**: All streak calculations and daily flashcard queues rely on local device date (`java.time.LocalDate`).
- **AI Local Endpoint**: Default local AI endpoint configured for Ollama on emulator: `http://10.0.2.2:11434/v1` with model `llama3`.
- **Packet Tracer**: Labs are implemented as a robust progress and verification command tracker rather than a live network packet simulator.
