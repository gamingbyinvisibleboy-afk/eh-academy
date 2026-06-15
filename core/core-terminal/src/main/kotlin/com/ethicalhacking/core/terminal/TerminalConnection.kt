package com.ethicalhacking.core.terminal

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

// ── Shell session (PTY — persistent interactive shell) ─────────────────────
interface ShellSession {
    val output: Flow<TerminalOutput>
    val isOpen: StateFlow<Boolean>
    suspend fun send(input: String)
    suspend fun sendCtrlC()
    suspend fun sendCtrlD()
    suspend fun resize(cols: Int, rows: Int)
    suspend fun close()
}

// ── Core connection interface — implement for any backend ──────────────────
// SSH, Docker, WebSocket, CloudLab all implement this same interface.
// Lesson code never references a concrete type — always TerminalConnection.
interface TerminalConnection {
    val config: ConnectionConfig
    val isConnected: StateFlow<Boolean>

    /** Establish connection. */
    suspend fun connect(): Result<Unit>

    /** Gracefully close. */
    suspend fun disconnect()

    /** One-shot command execution — returns when command finishes. */
    suspend fun execute(command: String): TerminalResult

    /** Streaming execution — emits output lines as they arrive. */
    fun executeStream(command: String): Flow<TerminalOutput>

    /** Open an interactive PTY shell for commands that need state (cd, vim, python). */
    suspend fun openShell(): Result<ShellSession>

    /** Quick connectivity check — e.g. runs `echo ok`. */
    suspend fun ping(): Boolean
}
