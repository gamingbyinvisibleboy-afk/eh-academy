package com.ethicalhacking.feature.lesson

/**
 * A runnable command block embedded inside a lesson.
 * Authors define these in the lesson JSON; the UI shows a code block
 * with a "Run" button that feeds the command to TerminalPanel.
 */
data class LessonCommand(
    val id: String,
    val command: String,
    val description: String,
    val expectedOutputContains: List<String> = emptyList(),
    val isRequired: Boolean = false,
)

/** Per-command run state tracked during a lesson session. */
enum class LessonCommandStatus { PENDING, RUNNING, PASSED, FAILED }

data class LessonCommandResult(
    val commandId: String,
    val stdout: String,
    val passed: Boolean,
)
