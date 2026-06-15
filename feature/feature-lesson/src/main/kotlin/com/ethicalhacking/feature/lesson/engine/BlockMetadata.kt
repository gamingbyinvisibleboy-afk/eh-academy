package com.ethicalhacking.feature.lesson.engine

/**
 * Optional metadata that any block can carry.
 *
 * Metadata is presentation/authoring data — it does not affect lesson flow.
 * Every block inherits a default [BlockMetadata] via [LessonBlock.metadata].
 * Only blocks that need non-default values must declare an override in their
 * data class constructor.
 *
 * Current uses:
 *   - title/subtitle: displayed in future block headers or lesson outlines
 *   - icon: emoji or resource name for the block header chip
 *   - difficulty: drives future filtering and adaptive difficulty features
 *   - estimatedSeconds: feeds lesson time-estimate calculations
 *   - tags: drives search, topic filtering, and spaced-repetition scheduling
 */
data class BlockMetadata(
    val title: String? = null,
    val subtitle: String? = null,
    val icon: String? = null,
    val difficulty: Difficulty? = null,
    val estimatedSeconds: Int? = null,
    val tags: List<String> = emptyList(),
)

/**
 * Relative difficulty of a block or lesson.
 * Maps to UI colors and adaptive difficulty routing.
 */
enum class Difficulty { BEGINNER, INTERMEDIATE, ADVANCED, EXPERT }
