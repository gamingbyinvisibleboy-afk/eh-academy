package com.ethicalhacking.core.terminal

data class TerminalResult(
    val stdout: String,
    val stderr: String,
    val exitCode: Int,
    val durationMs: Long = 0,
) {
    val success: Boolean get() = exitCode == 0
    val output: String get() = if (stderr.isBlank()) stdout else "$stdout\n$stderr".trim()
}
