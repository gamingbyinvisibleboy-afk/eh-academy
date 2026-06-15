package com.ethicalhacking.core.analytics.model

data class StudyStats(
    val totalMinutesStudied: Long,
    val studyDates: List<String>,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val activeDaysThisWeek: Int,
    val activeDaysThisMonth: Int,
)
