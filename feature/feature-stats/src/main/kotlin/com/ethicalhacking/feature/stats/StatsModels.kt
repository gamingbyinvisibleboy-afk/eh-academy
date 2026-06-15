package com.ethicalhacking.feature.stats

data class HeatmapDay(
    val date: String,     // "yyyy-MM-dd"
    val lessonsCompleted: Int,
    val minutesStudied: Long,
)

data class CourseAccuracy(
    val courseId: String,
    val courseTitle: String,
    val correctAnswers: Int,
    val totalAnswers: Int,
    val accuracy: Float = if (totalAnswers > 0) correctAnswers.toFloat() / totalAnswers else 0f,
)

data class StatsState(
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val longestStreak: Int = 0,
    val totalLessons: Int = 0,
    val totalMinutes: Long = 0,
    val totalQuizzes: Int = 0,
    val averageQuizScore: Float = 0f,
    val heatmap: List<HeatmapDay> = emptyList(),   // last 52 weeks (364 days)
    val courseAccuracy: List<CourseAccuracy> = emptyList(),
    val weeklyXp: List<Pair<String, Int>> = emptyList(),   // last 8 weeks, ("Week 1", xp)
)
