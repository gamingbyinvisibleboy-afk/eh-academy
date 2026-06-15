package com.ethicalhacking.feature.lesson.engine

/**
 * A lesson is an ordered list of [LessonBlock]s.
 *
 * The engine renders blocks in the order they appear in [blocks].
 * Interactive blocks drive the flow forward via their FlowAction.
 *
 * There is no assumed structure — the content author decides everything:
 *
 *   Command lesson:   Why → Concept → Example → CommandInput → Summary
 *   Challenge lesson: RealWorld → Challenge → Hint → Solution → Summary
 *   Theory lesson:    Concept → MultipleChoice → MultipleChoice → Summary
 *   Assessment:       Assessment(questions = [MultipleChoice × 10], scope = COURSE)
 */
data class Lesson(
    val id: String,
    val title: String,
    val blocks: List<LessonBlock>,
    val xpReward: Int = 10,
    val estimatedMinutes: Int = 3,
    val tags: List<String> = emptyList(),
    val metadata: LessonMetadata = LessonMetadata(),
) {
    /** All interactive blocks in this lesson, in order. */
    val interactiveBlocks: List<LessonBlock.Interactive>
        get() = blocks.filterIsInstance<LessonBlock.Interactive>()

    /**
     * The interactive blocks that must be answered correctly for the lesson to
     * be marked complete. Includes ALL interactive block types, not just commands.
     * A theory lesson with only MultipleChoice will complete correctly.
     */
    val requiredInteractiveBlocks: List<LessonBlock.Interactive>
        get() = interactiveBlocks.filter { it.isRequired }
}

/** The result of a student's interaction with a single interactive block. */
data class BlockInteraction(
    val blockId: String,
    val input: String,
    val output: String = "",
    val isCorrect: Boolean,
)
