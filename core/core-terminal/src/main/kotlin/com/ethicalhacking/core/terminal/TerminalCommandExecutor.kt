package com.ethicalhacking.core.terminal

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

// Central execution engine — validates, runs, records every command.
// All callers (TerminalViewModel, LessonTerminalBridge, challenges) go through here.
@Singleton
class TerminalCommandExecutor @Inject constructor(
    private val sessionManager: TerminalSessionManager,
    private val permissionManager: TerminalPermissionManager,
    private val historyRepo: TerminalHistoryRepository,
) {
    /** Execute a command on the active session. Emits output lines + final system line. */
    fun execute(
        command: TerminalCommand,
        level: LessonLevel = LessonLevel.UNRESTRICTED,
        customBlocklist: List<String> = emptyList(),
        configId: String? = null,
    ): Flow<TerminalOutput> = flow {
        // 1. Validate
        val validation = permissionManager.canExecute(command, level, customBlocklist)
        if (!validation.isAllowed) {
            emit(TerminalOutput(permissionManager.blockedMessage(validation), OutputType.SYSTEM))
            return@flow
        }

        // 2. Emit the command itself so UI can show "$ cmd"
        emit(TerminalOutput("$ ${command.raw}", OutputType.COMMAND))

        // 3. Get connection
        val targetId = configId ?: sessionManager.activeConfigId
        ?: run {
            emit(TerminalOutput("No active connection. Go to Settings → Terminal to connect.", OutputType.ERROR))
            return@flow
        }
        val connResult = sessionManager.getOrConnect(targetId)
        if (connResult.isFailure) {
            emit(TerminalOutput("Connection failed: ${connResult.exceptionOrNull()?.message}", OutputType.ERROR))
            return@flow
        }
        val conn = connResult.getOrThrow()

        // 4. Stream execution
        val startMs = System.currentTimeMillis()
        val stdoutLines = mutableListOf<String>()
        val stderrLines = mutableListOf<String>()

        conn.executeStream(command.raw).collect { line ->
            emit(line)
            when (line.type) {
                OutputType.STDOUT -> stdoutLines += line.text
                OutputType.STDERR -> stderrLines += line.text
                else -> Unit
            }
        }

        // 5. Record to history
        val result = TerminalResult(
            stdout = stdoutLines.joinToString("\n"),
            stderr = stderrLines.joinToString("\n"),
            exitCode = 0,
            durationMs = System.currentTimeMillis() - startMs,
        )
        historyRepo.record(command, result)
    }
}
