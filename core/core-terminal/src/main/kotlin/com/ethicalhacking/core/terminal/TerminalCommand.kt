package com.ethicalhacking.core.terminal

import java.util.UUID

data class TerminalCommand(
    val id: String = UUID.randomUUID().toString(),
    val raw: String,
    val sessionId: String,
    val lessonId: String? = null,
    val courseId: String? = null,
    val timestampMs: Long = System.currentTimeMillis(),
    val source: CommandSource = CommandSource.USER,
)

enum class CommandSource {
    USER,         // typed by student
    LESSON,       // injected from lesson "run this" button
    CHALLENGE,    // part of a challenge verification
    SYSTEM,       // internal app command (e.g., `whoami` for connection test)
}
