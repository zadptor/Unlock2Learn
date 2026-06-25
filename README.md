# Learn to Unlock

A Kotlin Android parental control app that turns screen time into learning time.

Children earn device access by completing homework, answering quizzes, and learning with an AI tutor. Parents can manage learning goals, screen-time limits, content rules, and usage visibility from a structured parental control experience.

## Core Idea

Learn to Unlock is built around a simple rule:

> Learn first, unlock later.

Instead of only blocking device usage, the app encourages children to earn screen time through positive learning activities such as:

* Homework completion
* Quiz challenges
* Subject-based learning goals
* AI tutor interaction
* Reward-based progress

## Features

* Gamified screen-time unlocking
* Homework and quiz-based access control
* AI tutor support using Gemini
* Parent-configurable learning goals
* Subject and difficulty configuration
* Screen-time reward system
* Bedtime and daily usage scheduling
* App usage reporting
* Kid-friendly learning flow
* Parent-focused control panel

## Tech Stack

* Kotlin
* Android
* Jetpack Compose
* Material 3
* Gradle Kotlin DSL
* Firebase AI
* Gemini API
* Room
* Retrofit
* OkHttp
* Moshi
* Kotlin Coroutines
* Robolectric
* Roborazzi

## Project Structure

```text
learn-to-unlock/
├── app/                 # Android application module
├── gradle/              # Gradle wrapper and version catalog
├── assets/              # AI Studio generated assets
├── .env.example         # Example environment configuration
├── build.gradle.kts     # Root Gradle configuration
├── settings.gradle.kts  # Gradle project settings
└── README.md
```

## Requirements

* Android Studio
* Android SDK
* Kotlin-supported Android Gradle setup
* Gemini API key

## Local Setup

1. Clone the repository.

```bash
git clone https://github.com/zadptor/learn-to-unlock.git
cd learn-to-unlock
```

2. Open the project in Android Studio.

3. Create a `.env` file in the project root.

```env
GEMINI_API_KEY=your_gemini_api_key_here
```

4. Sync Gradle.

5. Run the app on an Android emulator or physical device.

## Notes

This project was generated from the Google AI Studio Android template and is being extended into a Kotlin-based gamified parental control app.

Some Android parental control features may require additional Android platform permissions, device admin APIs, accessibility services, or family-management integrations depending on the final implementation scope.

## Roadmap

* Parent dashboard
* Child learning dashboard
* Quiz engine
* AI tutor conversation flow
* Homework verification flow
* Screen-time unlock rules
* App usage analytics
* Content filtering settings
* Bedtime scheduler
* Reward and achievement system

## Repository Description

An AI-powered Kotlin Android parental control app where children earn screen time by completing homework, passing quizzes, and learning with an AI tutor.
