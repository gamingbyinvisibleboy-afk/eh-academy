package com.ethicalhacking.feature.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.terminal.CommandTestResult
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionStatusManager
import com.ethicalhacking.core.terminal.ConnectionTestReport
import com.ethicalhacking.core.terminal.ConnectionTestRunner
import com.ethicalhacking.core.terminal.ConnectionVerificationEngine
import com.ethicalhacking.core.terminal.SshAuthMethod
import com.ethicalhacking.core.terminal.VerificationReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

// ── Step definitions ─────────────────────────────────────────────────────────

enum class SetupStep(
    val index: Int,
    val title: String,
    val subtitle: String,
    val emoji: String,
) {
    INSTALL_TERMUX(1,  "Install Termux",            "Get the terminal emulator",         "📦"),
    INSTALL_OPENSSH(2, "Install OpenSSH",           "Add SSH server capability",          "🔐"),
    CONFIGURE_SSH(3,   "Configure SSH",             "Set your login password",            "🔑"),
    START_SERVER(4,    "Start SSH Server",          "Launch the sshd daemon",             "🚀"),
    FIND_DETAILS(5,    "Find Connection Details",   "Get your IP and username",           "🔍"),
    CONNECT(6,         "Connect from App",          "Enter your SSH credentials",         "🔗"),
    TEST(7,            "Connection Test",           "Verify everything works",            "✅"),
    PRACTICE(8,        "Practice Commands",         "Try basic Linux commands",           "💻"),
    COMPLETE(9,        "Setup Complete",            "You're ready to hack!",              "🎉"),
    ;

    val progress: Float get() = index.toFloat() / values().size
    val isFirst:  Boolean get() = this == INSTALL_TERMUX
    val isLast:   Boolean get() = this == COMPLETE

    fun next(): SetupStep? = values().getOrNull(ordinal + 1)
    fun prev(): SetupStep? = values().getOrNull(ordinal - 1)
}

// ── Practice command definitions ─────────────────────────────────────────────

data class PracticeCommand(
    val id: String,
    val command: String,
    val description: String,
    val successContains: String = "",
)

val PRACTICE_COMMANDS = listOf(
    PracticeCommand("p1", "pwd",            "Print current directory",       "/"),
    PracticeCommand("p2", "ls",             "List files",                    ""),
    PracticeCommand("p3", "ls -la",         "List all files with details",   "total"),
    PracticeCommand("p4", "mkdir test_folder", "Create a test folder",       ""),
    PracticeCommand("p5", "cd test_folder && pwd", "Enter folder and confirm location", "test_folder"),
    PracticeCommand("p6", "echo 'Hello, EH Academy!' > welcome.txt && cat welcome.txt", "Create and read a file", "EH Academy"),
)

// ── UI state ──────────────────────────────────────────────────────────────────

data class TermuxSetupState(
    val currentStep: SetupStep = SetupStep.INSTALL_TERMUX,
    val completedSteps: Set<SetupStep> = emptySet(),
    // Connection form (step 6)
    val host: String = "127.0.0.1",
    val port: String = "8022",
    val username: String = "",
    val password: String = "",
    val isConnecting: Boolean = false,
    val connectError: String? = null,
    // Test results (step 7)
    val testReport: ConnectionTestReport? = null,
    val isTesting: Boolean = false,
    // Practice results (step 8)
    val practiceResults: Map<String, CommandTestResult> = emptyMap(),
    val runningCommandId: String? = null,
    // Verification (step 9)
    val verificationReport: VerificationReport? = null,
    val lessonComplete: Boolean = false,
) {
    val connectFormValid: Boolean
        get() = host.isNotBlank() && username.isNotBlank() && password.isNotBlank() &&
                port.toIntOrNull() != null

    fun stepCompleted(step: SetupStep) = step in completedSteps

    val overallProgress: Float
        get() = completedSteps.size.toFloat() / SetupStep.values().size
}

@HiltViewModel
class TermuxSetupViewModel @Inject constructor(
    private val statusManager: ConnectionStatusManager,
    private val testRunner: ConnectionTestRunner,
    private val verificationEngine: ConnectionVerificationEngine,
) : ViewModel() {

    private val _state = MutableStateFlow(TermuxSetupState())
    val state: StateFlow<TermuxSetupState> = _state.asStateFlow()

    val connectionState = statusManager.state
        .stateIn(viewModelScope, SharingStarted.Eagerly, com.ethicalhacking.core.terminal.GlobalConnectionState())

    // ── Navigation ──────────────────────────────────────────────────────────

    fun goNext() {
        val s = _state.value
        val nextStep = s.currentStep.next() ?: return
        // Mark current step done when advancing
        _state.update { it.copy(
            completedSteps = it.completedSteps + it.currentStep,
            currentStep = nextStep,
        ) }
        onStepEntered(nextStep)
    }

    fun goBack() {
        val prev = _state.value.currentStep.prev() ?: return
        _state.update { it.copy(currentStep = prev) }
    }

    fun jumpTo(step: SetupStep) {
        _state.update { it.copy(currentStep = step) }
        onStepEntered(step)
    }

    private fun onStepEntered(step: SetupStep) {
        when (step) {
            SetupStep.TEST     -> if (_state.value.testReport == null) runConnectionTest()
            SetupStep.COMPLETE -> buildVerificationReport()
            else               -> Unit
        }
    }

    // ── Step 6: Connection form ──────────────────────────────────────────────

    fun setHost(v: String)     = _state.update { it.copy(host = v, connectError = null) }
    fun setPort(v: String)     = _state.update { it.copy(port = v, connectError = null) }
    fun setUsername(v: String) = _state.update { it.copy(username = v, connectError = null) }
    fun setPassword(v: String) = _state.update { it.copy(password = v, connectError = null) }

    fun fillTermuxDefaults() {
        _state.update { it.copy(host = "127.0.0.1", port = "8022", connectError = null) }
    }

    fun connect() {
        val s = _state.value
        if (!s.connectFormValid) {
            _state.update { it.copy(connectError = "Fill all fields before connecting") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isConnecting = true, connectError = null) }
            val result = runCatching {
                val config = ConnectionConfig.Ssh(
                    id   = UUID.randomUUID().toString(),
                    name = "Termux Setup",
                    host = s.host.trim(),
                    port = s.port.toIntOrNull() ?: 8022,
                    username   = s.username.trim(),
                    authMethod = SshAuthMethod.Password(s.password),
                )
                statusManager.connect(config)
            }.getOrElse { err -> Result.failure(err) }

            result.fold(
                onSuccess = {
                    _state.update { it.copy(
                        isConnecting = false,
                        completedSteps = it.completedSteps + SetupStep.CONNECT,
                    ) }
                },
                onFailure = { err ->
                    _state.update { it.copy(
                        isConnecting = false,
                        connectError = err.message ?: "Connection failed",
                    ) }
                },
            )
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            statusManager.disconnect()
            _state.update { it.copy(completedSteps = it.completedSteps - SetupStep.CONNECT) }
        }
    }

    // ── Step 7: Connection test ──────────────────────────────────────────────

    fun runConnectionTest() {
        viewModelScope.launch {
            _state.update { it.copy(isTesting = true, testReport = null) }
            val report = testRunner.runConnectionTest()
            if (report.allPassed) {
                verificationEngine.recordTestCommandsPassed()
                val whoami = report.results.firstOrNull { it.command == "whoami" }?.output ?: ""
                if (whoami.isNotBlank()) verificationEngine.recordWhoami(whoami)
                _state.update { it.copy(completedSteps = it.completedSteps + SetupStep.TEST) }
            }
            _state.update { it.copy(isTesting = false, testReport = report) }
        }
    }

    // ── Step 8: Practice commands ────────────────────────────────────────────

    fun runPracticeCommand(cmd: PracticeCommand) {
        viewModelScope.launch {
            _state.update { it.copy(runningCommandId = cmd.id) }
            val result = testRunner.runCommand(cmd.command)

            // Track milestones
            when (cmd.id) {
                "p4" -> if (result.passed) verificationEngine.recordFolderCreated(result.output)
                "p5" -> if (result.passed && result.output.contains("test_folder"))
                    verificationEngine.recordDirectoryChanged(result.output)
            }

            _state.update { s ->
                s.copy(
                    runningCommandId = null,
                    practiceResults  = s.practiceResults + (cmd.id to result),
                )
            }
            checkPracticeComplete()
        }
    }

    private fun checkPracticeComplete() {
        val results = _state.value.practiceResults
        val allRan = PRACTICE_COMMANDS.all { it.id in results }
        if (allRan) _state.update { it.copy(completedSteps = it.completedSteps + SetupStep.PRACTICE) }
    }

    // ── Step 9: Verification ─────────────────────────────────────────────────

    private fun buildVerificationReport() {
        val report = verificationEngine.verify()
        _state.update { it.copy(
            verificationReport = report,
            lessonComplete = report.allPassed,
        ) }
    }

    fun retryTest() {
        _state.update { it.copy(testReport = null) }
        runConnectionTest()
    }

    override fun onCleared() {
        super.onCleared()
        verificationEngine.reset()
    }
}
