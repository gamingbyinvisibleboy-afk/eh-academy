package com.ethicalhacking.feature.lesson.engine

/**
 * Defines what happens after a student completes an interactive block.
 *
 * Used in CommandInput.onSuccess / onFailure,
 * MultipleChoice.onSuccess / onFailure, etc.
 *
 * The lesson engine applies the action to determine which blocks
 * become visible next, or whether to jump/insert/complete.
 */
sealed class FlowAction {

    /** Proceed to the next block(s) in the lesson list (default). */
    data object NextBlock : FlowAction()

    /**
     * Reveal the Hint block that immediately follows the current block.
     * If no Hint follows, falls back to NextBlock.
     * Default onFailure for most interactive blocks.
     */
    data object ShowHint : FlowAction()

    /**
     * Jump to a specific block by its ID, skipping everything in between.
     * The target block must exist in the lesson's block list.
     */
    data class JumpTo(val blockId: String) : FlowAction()

    /**
     * Insert a list of blocks immediately after the current block.
     * Useful for dynamically injecting remediation content.
     */
    data class InsertBlocks(val blocks: List<LessonBlock>) : FlowAction()

    /**
     * Mark the lesson (or scope defined by Assessment.scope) as complete.
     * Persists progress and unlocks the next lesson/module/course.
     */
    data object MarkComplete : FlowAction()

    /**
     * Allow the student to retry the current block without penalty.
     * The input is cleared and the block returns to Question phase.
     */
    data object Retry : FlowAction()

    /**
     * Show a recommendations summary after a failed Assessment.
     * Lists which topic areas the student should review before retrying.
     */
    data object ShowRecommendations : FlowAction()
}
