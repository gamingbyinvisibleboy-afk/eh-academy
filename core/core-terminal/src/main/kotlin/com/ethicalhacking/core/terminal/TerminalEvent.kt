package com.ethicalhacking.core.terminal

sealed class TerminalEvent {
    data class CommandExecuted(
        val command: TerminalCommand,
        val result: TerminalResult,
    ) : TerminalEvent()

    data class ConnectionEstablished(val configId: String, val host: String) : TerminalEvent()
    data class ConnectionLost(val configId: String, val reason: String) : TerminalEvent()
    data class ConnectionFailed(val configId: String, val error: String) : TerminalEvent()

    data class OutputReceived(val line: TerminalOutput) : TerminalEvent()
    data class CommandBlocked(val raw: String, val reason: String) : TerminalEvent()

    object SessionCleared : TerminalEvent()
    object ShellOpened : TerminalEvent()
    object ShellClosed : TerminalEvent()
}
