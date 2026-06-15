package com.ethicalhacking.feature.lesson

/**
 * A free-form practice section within a lesson.
 * The user can run any allowed command and experiment before the formal lab.
 */
data class LessonPractice(
    val instructions: String,
    val suggestedCommands: List<LessonCommand> = emptyList(),
    val hints: List<String> = emptyList(),
)
