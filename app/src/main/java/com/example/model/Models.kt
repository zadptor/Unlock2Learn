package com.example.model

enum class QuestionType {
    MULTIPLE_CHOICE, TEXT_INPUT
}

data class Question(
    val question: String,
    val options: List<String>,
    val correctAnswer: String,
    val type: QuestionType = QuestionType.MULTIPLE_CHOICE
)

data class ChildProfile(
    val name: String = "Alex",
    val level: Int = 4,
    val xp: Int = 350,
    val streak: Int = 7,
    val allowedScreenTimeMinutes: Int = 120,
    val remainingScreenTimeMinutes: Int = 0,
    val recentQuizzesTaken: Int = 0
)

data class AppConfig(
    val requiredScore: Int = 80,
    val questionsPerQuiz: Int = 5,
    val timeRewardMinutes: Int = 30,
    val topic: String = "General Knowledge",
    val childAge: Int = 10,
    val isPremiumActivated: Boolean = false,
    val useAiTutor: Boolean = false
)
