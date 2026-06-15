package com.ethicalhacking.feature.lesson

/**
 * The graded challenge at the end of a lesson.
 * Users must run the correct commands to pass and earn XP.
 */
data class LessonChallenge(
    val id: String,
    val title: String,
    val objective: String,
    val tasks: List<ChallengeTask>,
    val xpReward: Int = 50,
    val hints: List<String> = emptyList(),
)

data class ChallengeTask(
    val id: String,
    val description: String,
    val validationCommand: String,
    val successOutputContains: List<String>,
    val failureMessage: String = "Try again.",
)

data class ChallengeAttempt(
    val taskId: String,
    val command: String,
    val stdout: String,
    val passed: Boolean,
    val timestampMs: Long = System.currentTimeMillis(),
)
