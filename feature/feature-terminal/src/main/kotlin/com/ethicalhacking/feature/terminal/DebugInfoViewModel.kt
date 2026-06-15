package com.ethicalhacking.feature.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.terminal.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TerminalDebugState(
    val lastCommand: String = "",
    val lastOutput: String = "",
    val lastDurationMs: Long = 0L,
    val lastPassed: Boolean = false,
    val execCount: Int = 0,
    val commandInput: String = "",
    val isRunning: Boolean = false,
    val errorMessage: String? = null,
)

data class SessionDebugState(
    val activeSessions: List<String> = emptyList(),
    val activeConfigId: String? = null,
    val isConnected: Boolean = false,
    val uptimeMs: Long = 0L,
    val connectionHistory: List<String> = emptyList(),
)

/**
 * Shared ViewModel for all three debug screens (Terminal, Session, Verification).
 * Injects the core terminal singletons to expose raw state to debug UIs.
 */
@HiltViewModel
class DebugInfoViewModel @Inject constructor(
    val statusManager: ConnectionStatusManager,
    private val sessionManager: TerminalSessionManager,
    val verificationEngine: ConnectionVerificationEngine,
    private val testRunner: ConnectionTestRunner,
) : ViewModel() {

    val connectionState: StateFlow<GlobalConnectionState> = statusManager.state
        .stateIn(viewModelScope, SharingStarted.Eagerly, GlobalConnectionState())

    val verificationState: StateFlow<ConnectionVerificationEngine.VerificationState> =
        verificationEngine.state

    // ── Terminal debug state ──────────────────────────────────────────────────

    private val _termState = MutableStateFlow(TerminalDebugState())
    val termState: StateFlow<TerminalDebugState> = _termState.asStateFlow()

    // ── Session debug state ───────────────────────────────────────────────────

    private val _sessState = MutableStateFlow(SessionDebugState())
    val sessState: StateFlow<SessionDebugState> = _sessState.asStateFlow()

    init {
        connectionState
            .onEach { cs ->
                _sessState.update { s ->
                    s.copy(
                        activeConfigId = (cs.config as? ConnectionConfig.Ssh)?.id,
                        isConnected = cs.status is ConnectionStatus.Connected,
                        uptimeMs = cs.uptimeMs,
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    // ── Terminal debug: execute arbitrary command ────────────────────────────

    fun setCommandInput(v: String) = _termState.update { it.copy(commandInput = v, errorMessage = null) }

    fun executeCommand() {
        val cmd = _termState.value.commandInput.trim()
        if (cmd.isBlank()) return

        viewModelScope.launch {
            _termState.update { it.copy(isRunning = true, errorMessage = null) }

            val result = runCatching { testRunner.runCommand(cmd) }
                .getOrElse { err ->
                    CommandTestResult(cmd, err.message ?: "Error", false, 0L)
                }

            _termState.update { s ->
                s.copy(
                    isRunning = false,
                    lastCommand = cmd,
                    lastOutput = result.output,
                    lastDurationMs = result.durationMs,
                    lastPassed = result.passed,
                    execCount = s.execCount + 1,
                    commandInput = "",
                )
            }
        }
    }

    // ── Session debug: refresh session list ─────────────────────────────────

    fun refreshSessions() {
        _sessState.update { s ->
            s.copy(activeSessions = sessionManager.activeSessions())
        }
    }

    // ── Verification: run verification report ────────────────────────────────

    fun runVerification(): VerificationReport = verificationEngine.verify()

    fun resetVerification() = verificationEngine.reset()

    // ── Disconnect ────────────────────────────────────────────────────────────

    fun disconnect() {
        viewModelScope.launch { statusManager.disconnect() }
    }
}
