package com.ethicalhacking.core.terminal

enum class OutputType { STDOUT, STDERR, SYSTEM, COMMAND, ERROR }

data class TerminalOutput(
    val text: String,
    val type: OutputType,
    val timestampMs: Long = System.currentTimeMillis(),
) {
    val isError: Boolean get() = type == OutputType.STDERR || type == OutputType.ERROR
}
