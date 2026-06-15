package com.ethicalhacking.feature.lesson

/**
 * A required command the user must manually type to complete the lesson.
 * Verification: the command the user typed must match [command] (prefix match),
 * and the stdout must contain all strings in [expectedOutputContains].
 */
data class CommandSpec(
    val id: String,
    val command: String,
    val description: String = "",
    val expectedOutputContains: List<String> = emptyList(),
    val isRequired: Boolean = true,
)

/**
 * Production lesson model — one interactive lesson with embedded terminal.
 * Used by the debug lab now; future Linux/EH courses use the exact same type.
 *
 * Layout on screen:
 *   Explanation → Syntax block → Examples → Task → [Verification chips]
 *   ─────────────────────────────────────────────────────────────────────
 *   Embedded terminal (user types commands manually)
 *   ─────────────────────────────────────────────────────────────────────
 *   [ ← Previous ]                         [ Next Lesson → ]
 */
data class PracticeLesson(
    val id: String,
    val title: String,
    /** 2-4 sentence explanation of the concept being taught. */
    val explanation: String,
    /** Command syntax shown in a code block. Use \n for multiple lines. */
    val syntax: String,
    /** 0-3 concrete usage examples. */
    val examples: List<String> = emptyList(),
    /** One sentence describing what the user must do. */
    val task: String,
    /** Commands the user must execute to complete the lesson. */
    val commands: List<CommandSpec>,
    /** Optional hint shown under the task. */
    val hint: String = "",
)
