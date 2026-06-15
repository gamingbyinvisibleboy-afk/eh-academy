package com.ethicalhacking.feature.search

data class SearchResult(
    val courseId: String,
    val courseTitle: String,
    val topicId: String,
    val topicTitle: String,
    val lessonId: String,
    val lessonTitle: String,
    val lessonType: String,
    val tags: List<String>,
)
