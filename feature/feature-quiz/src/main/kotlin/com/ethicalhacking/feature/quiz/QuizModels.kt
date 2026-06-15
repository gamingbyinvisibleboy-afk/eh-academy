package com.ethicalhacking.feature.quiz

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String = "",
    val difficulty: String = "medium",
)

data class QuizData(
    val courseId: String,
    val topicId: String,
    val questions: List<QuizQuestion>,
)
