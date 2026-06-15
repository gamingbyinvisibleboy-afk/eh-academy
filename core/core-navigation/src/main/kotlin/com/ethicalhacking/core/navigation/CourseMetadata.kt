package com.ethicalhacking.core.navigation

/**
 * Curriculum-level metadata for a course.
 *
 * This is the course-level parallel to [com.ethicalhacking.feature.lesson.engine.LessonMetadata].
 * It carries discovery, filtering, and curriculum-graph data that the core engine and UI
 * can query without knowing anything about course internals.
 *
 * All fields are optional with sensible defaults. Existing [CourseEntry] implementations
 * inherit the default via the interface property and compile without changes.
 */
data class CourseMetadata(
    val description: String = "",
    val stages: List<String> = emptyList(),
    val estimatedHours: Int = 0,
    val tags: List<String> = emptyList(),
    val prerequisites: List<String> = emptyList(),
    val isPublished: Boolean = true,
    val version: Int = 1,
)
