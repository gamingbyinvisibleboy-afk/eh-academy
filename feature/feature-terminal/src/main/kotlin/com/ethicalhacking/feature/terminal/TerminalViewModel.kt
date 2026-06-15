package com.ethicalhacking.feature.terminal

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.terminal.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID
import javax.inject.Inject

private const val TAG = "TerminalVM"
private const val COMMAND_TIMEOUT_MS = 30_000L

@HiltViewModel
class TerminalViewModel @Inject constructor(
    private val executor: TerminalCommandExecutor,
    private val sessionManager: TerminalSessionManager,
    private val connectionRepo: ConnectionRepository,
    private val historyRepo: TerminalHistoryRepository,
    private val persistenceManager: SessionPersistenceManager,
) : ViewModel() {

    private val _state = MutableStateFlow(TerminalState())
    val state: StateFlow<TerminalState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<TerminalEvent>()
    val events: SharedFlow<TerminalEvent> = _events.asSharedFlow()

    var currentLessonLevel: LessonLevel = LessonLevel.BEGINNER
    var currentLessonId: String? = null
    var currentCourseId: String? = null

    private val sessionId = UUID.randomUUID().toString()

    init {
        viewModelScope.launch { tryRestoreSession() }
    }

    fun connect(configId: String) {
        viewModelScope.launch {
            _state.update { it.copy(connectionStatus = ConnectionStatus.Connecting) }
            sessionManager.getOrConnect(configId).fold(
                onSuccess = { conn ->
                    val cfg = conn.config
                    val host = if (cfg is ConnectionConfig.Ssh) cfg.host else "unknown"
                    val user = if (cfg is ConnectionConfig.Ssh) cfg.username else "user"
                    _state.update {
                        it.copy(
                            connectionStatus = ConnectionStatus.Connected(host, user),
                            activeConfigId = configId,
                        )
                    }
                    persistenceManager.saveSession(configId, currentLessonId)
                    _events.emit(TerminalEvent.ConnectionEstablished(configId, host))
                    appendSystem("✓ Connected to $host")
                },
                onFailure = { err ->
                    _state.update { it.copy(connectionStatus = ConnectionStatus.Failed(err.message ?: "Unknown error")) }
                    _events.emit(TerminalEvent.ConnectionFailed(configId, err.message ?: ""))
                },
            )
        }
    }

    fun runCommand(raw: String, customBlocklist: List<String> = emptyList()) {
        if (raw.isBlank()) return
        val cmd = TerminalCommand(
            raw = raw.trim(),
            sessionId = sessionId,
            lessonId = currentLessonId,
            courseId = currentCourseId,
            source = CommandSource.USER,
        )
        viewModelScope.launch {
            Log.d(TAG, "runCommand: '${cmd.raw}' configId=${_state.value.activeConfigId}")
            _state.update { it.copy(isExecuting = true, currentInput = "") }
            val stdoutLines = mutableListOf<String>()
            val stderrLines = mutableListOf<String>()
            val startMs = System.currentTimeMillis()

            val timedOut = withTimeoutOrNull(COMMAND_TIMEOUT_MS) {
                executor.execute(cmd, currentLessonLevel, customBlocklist, _state.value.activeConfigId)
                    .collect { line ->
                        appendOutput(line)
                        when (line.type) {
                            OutputType.STDOUT -> stdoutLines += line.text
                            OutputType.STDERR -> stderrLines += line.text
                            // ERROR lines (e.g. "No active connection") also captured so the
                            // lesson engine can detect them via TerminalResult.stderr
                            OutputType.ERROR  -> stderrLines += line.text
                            else -> Unit
                        }
                    }
                false // completed normally
            } ?: true // null return = timeout

            _state.update { s -> s.copy(isExecuting = false) }

            val result = if (timedOut) {
                Log.w(TAG, "runCommand: timed out after ${COMMAND_TIMEOUT_MS / 1000}s for '${cmd.raw}'")
                appendOutput(TerminalOutput("Command timed out after ${COMMAND_TIMEOUT_MS / 1000}s", OutputType.ERROR))
                TerminalResult(
                    stdout    = stdoutLines.joinToString("\n"),
                    stderr    = "Command execution timed out after ${COMMAND_TIMEOUT_MS / 1000}s",
                    exitCode  = -1,
                    durationMs = System.currentTimeMillis() - startMs,
                )
            } else {
                Log.d(TAG, "runCommand: complete — stdout=${stdoutLines.size} lines stderr=${stderrLines.size} lines")
                TerminalResult(
                    stdout    = stdoutLines.joinToString("\n"),
                    stderr    = stderrLines.joinToString("\n"),
                    exitCode  = 0,
                    durationMs = System.currentTimeMillis() - startMs,
                )
            }
            _events.emit(TerminalEvent.CommandExecuted(cmd, result))
        }
    }

    /** Used by lesson code blocks — same flow as user command but source = LESSON */
    fun runLessonCommand(raw: String) {
        if (raw.isBlank()) return
        val cmd = TerminalCommand(
            raw = raw.trim(),
            sessionId = sessionId,
            lessonId = currentLessonId,
            courseId = currentCourseId,
            source = CommandSource.LESSON,
        )
        viewModelScope.launch {
            Log.d(TAG, "runLessonCommand: '${cmd.raw}'")
            _state.update { it.copy(isExecuting = true) }
            val stdoutLines = mutableListOf<String>()
            val stderrLines = mutableListOf<String>()
            val startMs = System.currentTimeMillis()

            val timedOut = withTimeoutOrNull(COMMAND_TIMEOUT_MS) {
                executor.execute(cmd, currentLessonLevel, configId = _state.value.activeConfigId)
                    .collect { line ->
                        appendOutput(line)
                        when (line.type) {
                            OutputType.STDOUT -> stdoutLines += line.text
                            OutputType.STDERR -> stderrLines += line.text
                            OutputType.ERROR  -> stderrLines += line.text
                            else -> Unit
                        }
                    }
                false
            } ?: true

            _state.update { s -> s.copy(isExecuting = false) }

            val result = if (timedOut) {
                Log.w(TAG, "runLessonCommand: timed out for '${cmd.raw}'")
                TerminalResult(
                    stdout    = stdoutLines.joinToString("\n"),
                    stderr    = "Command execution timed out after ${COMMAND_TIMEOUT_MS / 1000}s",
                    exitCode  = -1,
                    durationMs = System.currentTimeMillis() - startMs,
                )
            } else {
                TerminalResult(
                    stdout    = stdoutLines.joinToString("\n"),
                    stderr    = stderrLines.joinToString("\n"),
                    exitCode  = 0,
                    durationMs = System.currentTimeMillis() - startMs,
                )
            }
            _events.emit(TerminalEvent.CommandExecuted(cmd, result))
        }
    }

    /**
     * Called by lesson screens to sync the terminal's local connection status
     * with the app-wide global SSH connection. This ensures TerminalPanel shows
     * the correct status even when the user connected via the TopAppBar SSH button.
     */
    fun syncFromGlobal(configId: String, host: String, username: String) {
        if (_state.value.activeConfigId == null || _state.value.connectionStatus !is ConnectionStatus.Connected) {
            _state.update { it.copy(
                connectionStatus = ConnectionStatus.Connected(host, username),
                activeConfigId = configId,
            ) }
        }
    }

    fun updateInput(text: String) {
        _state.update { it.copy(currentInput = text) }
    }

    fun clearOutput() {
        _state.update { it.copy(outputLines = emptyList()) }
        viewModelScope.launch { _events.emit(TerminalEvent.SessionCleared) }
    }

    fun disconnect() {
        viewModelScope.launch {
            _state.value.activeConfigId?.let { sessionManager.disconnect(it) }
            _state.update { it.copy(connectionStatus = ConnectionStatus.Disconnected, activeConfigId = null) }
            persistenceManager.clearSession()
        }
    }

    private suspend fun tryRestoreSession() {
        val restored = persistenceManager.restoreSession() ?: return
        currentLessonId = restored.lastLessonId
        connect(restored.config.id)
    }

    private fun appendOutput(line: TerminalOutput) {
        _state.update { s -> s.copy(outputLines = s.outputLines + line) }
    }

    private fun appendSystem(msg: String) {
        appendOutput(TerminalOutput(msg, OutputType.SYSTEM))
    }
}
