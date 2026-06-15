package com.ethicalhacking.core.lab

sealed class LabState {
    object Idle : LabState()
    object Initializing : LabState()
    data class Ready(val environment: LabEnvironment) : LabState()
    data class Running(
        val environment: LabEnvironment,
        val stepIndex: Int,
        val totalSteps: Int,
    ) : LabState()
    data class Completed(
        val labId: String,
        val score: Int,
        val maxScore: Int,
        val durationMs: Long,
    ) : LabState()
    data class Failed(val reason: String) : LabState()
    object Teardown : LabState()
}

val LabState.isActive: Boolean
    get() = this is LabState.Initializing || this is LabState.Ready || this is LabState.Running
