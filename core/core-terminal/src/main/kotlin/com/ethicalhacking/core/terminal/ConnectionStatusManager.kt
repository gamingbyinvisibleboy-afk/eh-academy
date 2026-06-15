package com.ethicalhacking.core.terminal

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ConnStatusManager"
private const val CONNECT_TIMEOUT_MS = 15_000L

/**
 * Singleton source of truth for the app-wide SSH connection state.
 * Every connect() call is fully wrapped — the app will never crash from
 * a connection attempt, regardless of network state or SSH errors.
 */
@Singleton
class ConnectionStatusManager @Inject constructor(
    private val sessionManager: TerminalSessionManager,
    private val connectionRepo: ConnectionRepository,
) {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _state = MutableStateFlow(GlobalConnectionState())
    val state: StateFlow<GlobalConnectionState> = _state.asStateFlow()

    private var uptimeJob: Job? = null
    private var connectedAtMs = 0L

    suspend fun connect(config: ConnectionConfig): Result<Unit> {
        Log.d(TAG, "connect() called — ${config.type} ${describeConfig(config)}")

        _state.update { it.copy(status = ConnectionStatus.Connecting, config = config) }

        // Save config so it survives restarts
        runCatching { connectionRepo.save(config) }
            .onFailure { Log.w(TAG, "Failed to save config: ${it.message}") }

        val configId = (config as? ConnectionConfig.Ssh)?.id ?: run {
            val err = "Only SSH connections are supported"
            Log.e(TAG, err)
            _state.update { it.copy(status = ConnectionStatus.Failed(err)) }
            return Result.failure(IllegalArgumentException(err))
        }

        return runCatching {
            Log.d(TAG, "Starting SSH connection (timeout=${CONNECT_TIMEOUT_MS}ms)…")
            withTimeout(CONNECT_TIMEOUT_MS) {
                sessionManager.getOrConnect(configId)
            }
        }
            .getOrElse { timeoutOrOtherErr ->
                Log.e(TAG, "connect() outer catch: ${timeoutOrOtherErr.javaClass.simpleName}: ${timeoutOrOtherErr.message}", timeoutOrOtherErr)
                Result.failure(timeoutOrOtherErr)
            }
            .fold(
                onSuccess = {
                    val ssh = config as ConnectionConfig.Ssh
                    connectedAtMs = System.currentTimeMillis()
                    _state.update { s ->
                        s.copy(status = ConnectionStatus.Connected(ssh.host, ssh.username), config = config)
                    }
                    startUptimeTimer()
                    Log.d(TAG, "Connected ✓  ${ssh.host}:${ssh.port}")
                    Result.success(Unit)
                },
                onFailure = { err ->
                    val msg = friendlyError(err)
                    Log.e(TAG, "Connection failed: $msg", err)
                    _state.update { it.copy(status = ConnectionStatus.Failed(msg)) }
                    Result.failure(Exception(msg, err))
                },
            )
    }

    suspend fun connectById(configId: String): Result<Unit> {
        val config = connectionRepo.getById(configId)
            ?: return Result.failure(IllegalArgumentException("Config not found: $configId"))
        return connect(config)
    }

    suspend fun disconnect() {
        Log.d(TAG, "disconnect()")
        uptimeJob?.cancel()
        val configId = (_state.value.config as? ConnectionConfig.Ssh)?.id
        configId?.let { runCatching { sessionManager.disconnect(it) } }
        _state.value = GlobalConnectionState()
    }

    val isConnected: Boolean get() = _state.value.status is ConnectionStatus.Connected
    val activeConfigId: String? get() = (_state.value.config as? ConnectionConfig.Ssh)?.id

    /** Last error message (if any) — useful for debug screens. */
    val lastError: String?
        get() = (_state.value.status as? ConnectionStatus.Failed)?.error

    private fun startUptimeTimer() {
        uptimeJob?.cancel()
        uptimeJob = scope.launch {
            while (true) {
                delay(1_000)
                _state.update { it.copy(uptimeMs = System.currentTimeMillis() - connectedAtMs) }
            }
        }
    }

    private fun describeConfig(config: ConnectionConfig): String =
        (config as? ConnectionConfig.Ssh)?.let { "${it.username}@${it.host}:${it.port}" } ?: "unknown"

    private fun friendlyError(err: Throwable): String = when {
        err.message?.contains("timeout", ignoreCase = true) == true ||
        err is kotlinx.coroutines.TimeoutCancellationException ->
            "Connection timed out. Is Termux SSH server running? (sshd)"
        err.message?.contains("Auth fail", ignoreCase = true) == true ||
        err.message?.contains("authentication", ignoreCase = true) == true ->
            "Authentication failed. Check username and password."
        err.message?.contains("Connection refused", ignoreCase = true) == true ->
            "Connection refused. Start SSH in Termux: sshd"
        err.message?.contains("No route to host", ignoreCase = true) == true ||
        err.message?.contains("Network is unreachable", ignoreCase = true) == true ->
            "Network unreachable. Are both devices on the same WiFi?"
        err.message?.contains("factory", ignoreCase = true) == true ->
            "App initialization error. Please restart the app."
        err.message?.contains("ECONNREFUSED", ignoreCase = true) == true ->
            "SSH server not running on port ${(_state.value.config as? ConnectionConfig.Ssh)?.port}."
        else -> err.message?.take(120) ?: "Unknown connection error"
    }
}
