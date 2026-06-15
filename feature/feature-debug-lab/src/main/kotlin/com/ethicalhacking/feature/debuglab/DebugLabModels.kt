package com.ethicalhacking.feature.debuglab

import com.ethicalhacking.feature.lesson.PracticeLesson

data class DebugModule(
    val id: String,
    val title: String,
    val emoji: String,
    val color: Long,
    val description: String,
    val lessons: List<PracticeLesson>,
)
