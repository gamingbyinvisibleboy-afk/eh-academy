package com.ethicalhacking.feature.lesson.engine

/**
 * Curriculum-level metadata attached to every lesson.
 *
 * This is distinct from [BlockMetadata], which describes a single block's
 * presentation attributes. [LessonMetadata] describes how the lesson fits
 * into the broader learning graph: which course it belongs to, what stage
 * it sits in, and which lessons must be completed before it is unlocked.
 *
 * All fields are optional with sensible defaults so existing lessons that
 * predate this class compile without modification.
 */
data class LessonMetadata(
    val courseId: String = "",
    val stage: String = "",
    val prerequisites: List<String> = emptyList(),
    val difficulty: Difficulty = Difficulty.BEGINNER,
    val isPublished: Boolean = true,
    val version: Int = 1,
)
