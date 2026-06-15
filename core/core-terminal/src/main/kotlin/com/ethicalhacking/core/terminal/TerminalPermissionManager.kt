package com.ethicalhacking.core.terminal

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TerminalPermissionManager @Inject constructor(
    private val whitelistRepo: CommandWhitelistRepository,
) {
    suspend fun canExecute(
        command: TerminalCommand,
        level: LessonLevel,
        customBlocklist: List<String> = emptyList(),
    ): ValidationResult = CommandValidator.validate(command.raw, level, customBlocklist)

    /** Returns human-readable reason for UI display. */
    fun blockedMessage(result: ValidationResult): String = when (result) {
        is ValidationResult.Allowed -> ""
        is ValidationResult.BlockedDangerous -> "⛔ ${result.reason}"
        is ValidationResult.BlockedLevel -> "🔒 ${result.reason}"
        is ValidationResult.BlockedCustom -> "⚠️ ${result.reason}"
    }
}
