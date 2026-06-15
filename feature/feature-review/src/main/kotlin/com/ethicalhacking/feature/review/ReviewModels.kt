package com.ethicalhacking.feature.review

data class ReviewItem(
    val lessonId: String,
    val courseId: String,
    val topicId: String,
    val lessonTitle: String,
    val courseTitle: String,
    val lastStudiedDate: String,   // "yyyy-MM-dd"
    val correctStreak: Int,        // how many times answered correctly in a row
    val dueDate: String,           // next review date
    val strength: Float,           // 0.0 (needs review) → 1.0 (mastered)
)

data class ReviewSession(
    val items: List<ReviewItem>,
    val current: Int = 0,
    val xpEarned: Int = 0,
    val completed: Boolean = false,
)
