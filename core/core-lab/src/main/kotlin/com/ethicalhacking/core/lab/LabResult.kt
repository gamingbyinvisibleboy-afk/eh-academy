package com.ethicalhacking.core.lab

data class LabResult(
    val labId: String,
    val courseId: String,
    val lessonId: String,
    val passed: Boolean,
    val score: Int,
    val maxScore: Int,
    val completedSteps: List<String>,
    val failedSteps: List<String>,
    val durationMs: Long,
    val timestampMs: Long = System.currentTimeMillis(),
    val feedback: String = "",
) {
    val percentage: Int get() = if (maxScore == 0) 0 else (score * 100) / maxScore
    val xpEarned: Int get() = if (passed) (score / 10).coerceAtLeast(5) else 0
}
