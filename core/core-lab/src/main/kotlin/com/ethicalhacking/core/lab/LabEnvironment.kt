package com.ethicalhacking.core.lab

import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.LessonLevel

// Describes the runtime environment a lab runs inside.
// A LabEnvironment maps to one TerminalConnection configuration.
data class LabEnvironment(
    val id: String,
    val name: String,
    val type: EnvironmentType,
    val connectionConfig: ConnectionConfig?,   // null = not yet configured
    val lessonLevel: LessonLevel = LessonLevel.BEGINNER,
    val preSetupCommands: List<String> = emptyList(),  // run before lab starts
    val teardownCommands: List<String> = emptyList(),  // run after lab ends
    val metadata: Map<String, String> = emptyMap(),
)

enum class EnvironmentType(val displayName: String) {
    TERMUX("Termux (this device)"),
    SSH_MACHINE("SSH Machine / Laptop"),
    // DOCKER("Docker Container"),   // future
    // CLOUD_LAB("Cloud Lab"),       // future
    // BROWSER_VM("Browser VM"),     // future
}
