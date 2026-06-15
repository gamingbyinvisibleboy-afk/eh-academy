package com.ethicalhacking.feature.labs

import com.ethicalhacking.core.lab.LabEnvironment
import com.ethicalhacking.core.lab.LabResult
import com.ethicalhacking.core.lab.LabSession
import com.ethicalhacking.core.lab.LabState
import com.ethicalhacking.core.lab.LabStep
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionRepository
import com.ethicalhacking.core.terminal.TerminalSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LabRepository @Inject constructor(
    private val connectionRepo: ConnectionRepository,
    private val sessionManager: TerminalSessionManager,
) {
    private val _labState = MutableStateFlow<LabState>(LabState.Idle)
    val labState: StateFlow<LabState> = _labState.asStateFlow()

    private val _currentSession = MutableStateFlow<LabSession?>(null)
    val currentSession: StateFlow<LabSession?> = _currentSession.asStateFlow()

    private val completedLabs = mutableSetOf<String>()

    suspend fun startLab(environment: LabEnvironment, lessonId: String, courseId: String): Result<LabSession> {
        _labState.update { LabState.Initializing }
        return runCatching {
            val cfg = environment.connectionConfig
                ?: throw IllegalStateException("No connection configured for this lab")
            val configId = (cfg as? ConnectionConfig.Ssh)?.id
                ?: throw IllegalStateException("Only SSH labs supported currently")

            connectionRepo.save(cfg)
            val conn = sessionManager.getOrConnect(configId).getOrThrow()

            for (cmd in environment.preSetupCommands) {
                conn.execute(cmd)
            }

            val steps = buildDefaultSteps(environment)
            val session = LabSession(
                labId = environment.id,
                courseId = courseId,
                lessonId = lessonId,
                environment = environment,
                connection = conn,
                steps = steps,
                startedAtMs = System.currentTimeMillis(),
            )
            _currentSession.value = session
            _labState.update { LabState.Ready(environment) }
            session
        }.onFailure { err ->
            _labState.update { LabState.Failed(err.message ?: "Lab setup failed") }
        }
    }

    suspend fun completeLab(session: LabSession): LabResult {
        val completedIds = session.completedSteps.map { it.id }
        val failedIds = session.steps.filter { !it.completed }.map { it.id }
        val durationMs = System.currentTimeMillis() - session.startedAtMs

        _labState.update {
            LabState.Completed(
                labId = session.labId,
                score = session.score,
                maxScore = session.maxScore,
                durationMs = durationMs,
            )
        }
        completedLabs.add(session.labId)
        teardown(session)

        return LabResult(
            labId = session.labId,
            courseId = session.courseId,
            lessonId = session.lessonId,
            passed = session.score >= (session.maxScore * 0.7).toInt(),
            score = session.score,
            maxScore = session.maxScore,
            completedSteps = completedIds,
            failedSteps = failedIds,
            durationMs = durationMs,
        )
    }

    suspend fun teardown(session: LabSession) {
        _labState.update { LabState.Teardown }
        runCatching {
            for (cmd in session.environment.teardownCommands) {
                session.connection.execute(cmd)
            }
        }
        _labState.update { LabState.Idle }
        _currentSession.value = null
    }

    fun isCompleted(labId: String) = labId in completedLabs

    private fun buildDefaultSteps(env: LabEnvironment): List<LabStep> =
        env.preSetupCommands.mapIndexed { i, cmd ->
            LabStep(
                id = "step_$i",
                instruction = "Run: $cmd",
                expectedOutputContains = emptyList(),
                points = 10,
            )
        }.ifEmpty {
            listOf(LabStep(id = "step_0", instruction = "Complete the lab objective", points = 10))
        }
}
