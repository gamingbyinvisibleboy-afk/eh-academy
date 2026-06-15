package com.ethicalhacking.feature.path

data class PathCourseNode(
    val id: String,
    val title: String,
    val icon: String,
    val color: Long,
    val xpRequired: Int,
    val totalLessons: Int,
    val completedLessons: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val row: Int,       // visual row in the path grid
    val col: Int,       // 0 = left, 1 = center, 2 = right  (zigzag like Duolingo)
)

data class PathState(
    val nodes: List<PathCourseNode> = emptyList(),
    val totalXp: Int = 0,
    val streakDays: Int = 0,
)
