package com.ethicalhacking.core.common.models

data class Lesson(
    val id: String,
    val title: String,
    val type: String,
    val durationMin: Int,
    val difficulty: String = "beginner",
    val tags: List<String> = emptyList(),
)

data class Topic(
    val id: String,
    val title: String,
    val description: String,
    val lessons: List<Lesson>,
)

data class CourseData(
    val id: String,
    val title: String,
    val description: String,
    val version: String,
    val difficulty: String,
    val prerequisites: List<String>,
    val topics: List<Topic>,
) {
    val totalLessons: Int get() = topics.sumOf { it.lessons.size }
    val totalMinutes: Int get() = topics.sumOf { t -> t.lessons.sumOf { it.durationMin } }
}
