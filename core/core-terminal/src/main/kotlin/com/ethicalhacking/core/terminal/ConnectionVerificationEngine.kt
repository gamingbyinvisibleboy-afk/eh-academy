package com.ethicalhacking.core.terminal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class VerificationCheck(
    val id: String,
    val name: String,
    val description: String,
    val passed: Boolean,
    val detail: String = "",
)

data class VerificationReport(
    val checks: List<VerificationCheck>,
    val allPassed: Boolean,
    val completedAt: Long = System.currentTimeMillis(),
) {
    val passCount: Int  get() = checks.count { it.passed }
    val totalCount: Int get() = checks.size
    val percentage: Int get() = if (totalCount == 0) 0 else (passCount * 100) / totalCount
}

/**
 * Tracks which verification milestones the user has hit during the Termux
 * setup lesson. Call record*() methods as each milestone is reached,
 * then call [verify] to produce the final report.
 */
@Singleton
class ConnectionVerificationEngine @Inject constructor(
    private val statusManager: ConnectionStatusManager,
) {
    data class VerificationState(
        val sshConnected: Boolean = false,
        val testCommandsPassed: Boolean = false,
        val folderCreated: Boolean = false,
        val directoryChanged: Boolean = false,
        val whoamiOutput: String = "",
        val ipAddress: String = "",
    )

    private val _state = MutableStateFlow(VerificationState())
    val state: StateFlow<VerificationState> = _state.asStateFlow()

    fun recordTestCommandsPassed() {
        _state.update { it.copy(testCommandsPassed = true) }
    }

    fun recordFolderCreated(output: String = "") {
        _state.update { it.copy(folderCreated = true) }
    }

    fun recordDirectoryChanged(output: String = "") {
        _state.update { it.copy(directoryChanged = true) }
    }

    fun recordWhoami(output: String) {
        _state.update { it.copy(whoamiOutput = output.trim()) }
    }

    fun recordIpAddress(output: String) {
        val ipRegex = Regex("""inet (\d+\.\d+\.\d+\.\d+)""")
        val ip = ipRegex.find(output)?.groupValues?.getOrNull(1) ?: ""
        _state.update { it.copy(ipAddress = ip) }
    }

    fun verify(): VerificationReport {
        val s = _state.value
        val connected = statusManager.isConnected

        val checks = listOf(
            VerificationCheck(
                id = "ssh_connected",
                name = "SSH Connected",
                description = "App is connected to Termux via SSH",
                passed = connected,
                detail = if (connected) statusManager.state.value.displayAddress ?: "" else "Not connected",
            ),
            VerificationCheck(
                id = "test_commands",
                name = "Test Commands Passed",
                description = "whoami, pwd, uname -a, date all returned output",
                passed = s.testCommandsPassed,
                detail = if (s.whoamiOutput.isNotEmpty()) "User: ${s.whoamiOutput}" else "",
            ),
            VerificationCheck(
                id = "folder_created",
                name = "Folder Created",
                description = "mkdir test_folder executed successfully",
                passed = s.folderCreated,
            ),
            VerificationCheck(
                id = "dir_changed",
                name = "Directory Navigation",
                description = "cd test_folder && pwd completed",
                passed = s.directoryChanged,
            ),
        )

        return VerificationReport(
            checks = checks,
            allPassed = checks.all { it.passed },
        )
    }

    fun reset() {
        _state.value = VerificationState()
    }
}
