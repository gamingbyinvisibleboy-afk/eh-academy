package com.ethicalhacking.feature.lesson

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.common.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CommandVerifyStatus { PENDING, VERIFIED }

@HiltViewModel
class PracticeLessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    val courseId: String = checkNotNull(savedStateHandle["courseId"])
    val lessonId: String = checkNotNull(savedStateHandle["lessonId"])

    private val progressRepo = ProgressRepository(context)

    private val _commandStatuses = MutableStateFlow<Map<String, CommandVerifyStatus>>(emptyMap())
    val commandStatuses: StateFlow<Map<String, CommandVerifyStatus>> = _commandStatuses.asStateFlow()

    private val _isComplete = MutableStateFlow(false)
    val isComplete: StateFlow<Boolean> = _isComplete.asStateFlow()

    init {
        // Check if this lesson was already completed in a previous session
        viewModelScope.launch {
            val completed = progressRepo.completedLessons(courseId).first()
            if (lessonId in completed) _isComplete.value = true
        }
    }

    /**
     * Called whenever a command finishes executing in the terminal.
     * Checks whether the executed command satisfies any pending required commands,
     * and marks the lesson complete when all required commands are verified.
     */
    fun onCommandExecuted(raw: String, stdout: String, stderr: String, commands: List<CommandSpec>) {
        val rawTrimmed = raw.trim()
        var changed = false

        for (spec in commands) {
            if (_commandStatuses.value[spec.id] == CommandVerifyStatus.VERIFIED) continue

            if (!commandMatches(rawTrimmed, spec.command)) continue

            val combinedOutput = if (stderr.isBlank()) stdout else "$stdout\n$stderr"
            val outputPasses = spec.expectedOutputContains.isEmpty() ||
                spec.expectedOutputContains.all { expected ->
                    combinedOutput.contains(expected, ignoreCase = true)
                }

            if (outputPasses) {
                _commandStatuses.update { it + (spec.id to CommandVerifyStatus.VERIFIED) }
                changed = true
            }
        }

        if (changed) checkCompletion(commands)
    }

    /**
     * Returns true if the executed command satisfies the specification.
     * Handles: exact match, prefix match (ls -la satisfies ls), compound commands (cd x && pwd).
     */
    private fun commandMatches(executed: String, spec: String): Boolean {
        val e = executed.trim()
        val s = spec.trim()
        return e == s ||
            e.startsWith("$s ") ||
            e.startsWith("$s\t") ||
            // For compound specs: "cd /tmp/debug_test && pwd"  — match if executed starts with the base cmd
            (s.contains("&&") && e == s) ||
            // Prefix match for the base command part
            e.split(" ")[0] == s.split(" ")[0] && e.startsWith(s)
    }

    private fun checkCompletion(commands: List<CommandSpec>) {
        val required = commands.filter { it.isRequired }
        if (required.isEmpty()) return
        val allVerified = required.all { _commandStatuses.value[it.id] == CommandVerifyStatus.VERIFIED }
        if (allVerified && !_isComplete.value) {
            _isComplete.value = true
            viewModelScope.launch {
                runCatching { progressRepo.markComplete(courseId, lessonId) }
            }
        }
    }

    fun resetLesson() {
        _commandStatuses.value = emptyMap()
    }
}
