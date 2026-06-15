package com.ethicalhacking.feature.lesson

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Tracks per-session progress for a single lesson: command statuses,
 * challenge attempts, and overall completion state.
 * Lives in the ViewModel scope — reset when the lesson is left.
 */
class LessonProgressTracker(private val lessonId: String) {

    private val _commandStatuses = MutableStateFlow<Map<String, LessonCommandStatus>>(emptyMap())
    val commandStatuses: StateFlow<Map<String, LessonCommandStatus>> = _commandStatuses.asStateFlow()

    private val _challengeAttempts = MutableStateFlow<List<ChallengeAttempt>>(emptyList())
    val challengeAttempts: StateFlow<List<ChallengeAttempt>> = _challengeAttempts.asStateFlow()

    private val _lessonCompleted = MutableStateFlow(false)
    val lessonCompleted: StateFlow<Boolean> = _lessonCompleted.asStateFlow()

    fun markCommandRunning(commandId: String) {
        _commandStatuses.update { it + (commandId to LessonCommandStatus.RUNNING) }
    }

    fun recordCommandResult(result: LessonCommandResult) {
        _commandStatuses.update {
            it + (result.commandId to if (result.passed) LessonCommandStatus.PASSED else LessonCommandStatus.FAILED)
        }
        checkCompletion()
    }

    fun recordChallengeAttempt(attempt: ChallengeAttempt) {
        _challengeAttempts.update { it + attempt }
        checkCompletion()
    }

    fun reset() {
        _commandStatuses.value = emptyMap()
        _challengeAttempts.value = emptyList()
        _lessonCompleted.value = false
    }

    fun commandStatus(commandId: String): LessonCommandStatus =
        _commandStatuses.value[commandId] ?: LessonCommandStatus.PENDING

    fun allRequiredCommandsPassed(requiredIds: List<String>): Boolean =
        requiredIds.all { _commandStatuses.value[it] == LessonCommandStatus.PASSED }

    private fun checkCompletion() {
        // Lesson is complete when all required commands passed (or no commands tracked yet means lesson completed via challenge).
        val statuses = _commandStatuses.value
        if (statuses.isEmpty()) return
        val allPassed = statuses.values.none { it == LessonCommandStatus.FAILED || it == LessonCommandStatus.PENDING }
        if (allPassed) _lessonCompleted.value = true
    }

    fun markCompleted() {
        _lessonCompleted.value = true
    }
}
