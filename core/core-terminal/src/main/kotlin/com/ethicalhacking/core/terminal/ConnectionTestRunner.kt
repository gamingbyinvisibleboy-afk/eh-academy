package com.ethicalhacking.core.terminal

import javax.inject.Inject
import javax.inject.Singleton

data class CommandTestResult(
    val command: String,
    val output: String,
    val passed: Boolean,
    val durationMs: Long,
)

data class ConnectionTestReport(
    val results: List<CommandTestResult>,
    val allPassed: Boolean,
    val testedAtMs: Long = System.currentTimeMillis(),
) {
    val passCount: Int  get() = results.count { it.passed }
    val failCount: Int  get() = results.count { !it.passed }
    val isEmpty: Boolean get() = results.isEmpty()
}

/**
 * Runs a standard set of verification commands through the active SSH session
 * and returns a [ConnectionTestReport] with per-command pass/fail.
 *
 * Used by the Termux Setup Lesson (step 7) and any future lab pre-check.
 */
@Singleton
class ConnectionTestRunner @Inject constructor(
    private val statusManager: ConnectionStatusManager,
    private val sessionManager: TerminalSessionManager,
) {
    /** Standard 4-command health check: identity, location, kernel, time. */
    private val defaultCommands = listOf(
        "whoami" to { output: String -> output.isNotBlank() },
        "pwd"    to { output: String -> output.startsWith("/") },
        "uname -a" to { output: String -> output.contains("Linux", ignoreCase = true) },
        "date"   to { output: String -> output.isNotBlank() },
    )

    suspend fun runConnectionTest(): ConnectionTestReport {
        val configId = statusManager.activeConfigId
            ?: return ConnectionTestReport(emptyList(), false)
        val conn = sessionManager.getSession(configId)
            ?: return ConnectionTestReport(emptyList(), false)

        val results = mutableListOf<CommandTestResult>()
        for ((cmd, validate) in defaultCommands) {
            val start = System.currentTimeMillis()
            val result = runCatching { conn.execute(cmd) }
            val duration = System.currentTimeMillis() - start
            val output = result.getOrNull()?.output?.trim() ?: result.exceptionOrNull()?.message ?: ""
            val passed = result.isSuccess && validate(output)
            results += CommandTestResult(cmd, output, passed, duration)
        }
        return ConnectionTestReport(results, results.all { it.passed })
    }

    /** Run a single command and return its result. */
    suspend fun runCommand(command: String): CommandTestResult {
        val configId = statusManager.activeConfigId
        val conn = configId?.let { sessionManager.getSession(it) }
            ?: return CommandTestResult(command, "Not connected", false, 0)

        val start = System.currentTimeMillis()
        val result = runCatching { conn.execute(command) }
        val duration = System.currentTimeMillis() - start
        val output = result.getOrNull()?.output?.trim() ?: result.exceptionOrNull()?.message ?: ""
        return CommandTestResult(command, output, result.isSuccess, duration)
    }
}
