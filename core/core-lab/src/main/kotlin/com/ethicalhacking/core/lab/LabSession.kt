package com.ethicalhacking.core.lab

import com.ethicalhacking.core.terminal.TerminalConnection
import java.util.UUID

// A LabSession ties one student attempt at a lab to a terminal connection + step tracking.
data class LabSession(
    val id: String = UUID.randomUUID().toString(),
    val labId: String,
    val courseId: String,
    val lessonId: String,
    val environment: LabEnvironment,
    val connection: TerminalConnection,
    val steps: List<LabStep>,
    val startedAtMs: Long = System.currentTimeMillis(),
) {
    val completedSteps: List<LabStep> get() = steps.filter { it.completed }
    val currentStep: LabStep? get() = steps.firstOrNull { !it.completed }
    val isComplete: Boolean get() = steps.all { it.completed }
    val score: Int get() = completedSteps.sumOf { it.points }
    val maxScore: Int get() = steps.sumOf { it.points }
}

data class LabStep(
    val id: String,
    val instruction: String,
    val hint: String = "",
    val expectedOutputContains: List<String> = emptyList(),  // auto-verify if non-empty
    val points: Int = 10,
    val completed: Boolean = false,
    val commandUsed: String? = null,
)
