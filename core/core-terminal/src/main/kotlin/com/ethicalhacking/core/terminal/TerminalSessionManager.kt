package com.ethicalhacking.core.terminal

import android.util.Log
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "TerminalSession"

@Singleton
class TerminalSessionManager @Inject constructor(
    private val connectionRepo: ConnectionRepository,
) {
    private val sessions = ConcurrentHashMap<String, TerminalConnection>()
    var activeConfigId: String? = null
        private set

    suspend fun getOrConnect(configId: String): Result<TerminalConnection> {
        Log.d(TAG, "getOrConnect: configId=$configId")

        val existing = sessions[configId]
        if (existing?.isConnected?.value == true) {
            Log.d(TAG, "Reusing existing connected session for $configId")
            return Result.success(existing)
        }

        val config = connectionRepo.getById(configId)
            ?: return Result.failure(Exception("Connection config '$configId' not found in repo"))

        // Wrap factory creation — throws if SshConnectionFactory was never registered
        val conn = runCatching { TerminalConnectionRegistry.create(config) }.getOrElse { err ->
            Log.e(TAG, "Factory creation failed: ${err.message}", err)
            return Result.failure(Exception("Terminal factory error: ${err.message}", err))
        }

        Log.d(TAG, "Connecting to ${(config as? ConnectionConfig.Ssh)?.let { "${it.host}:${it.port}" } ?: config.type}")
        val result = conn.connect()

        return if (result.isSuccess) {
            sessions[configId] = conn
            activeConfigId = configId
            Log.d(TAG, "Connection established: $configId")
            Result.success(conn)
        } else {
            val err = result.exceptionOrNull() ?: Exception("Unknown connection error")
            Log.e(TAG, "Connection failed: ${err.message}", err)
            Result.failure(err)
        }
    }

    fun getSession(configId: String): TerminalConnection? = sessions[configId]

    fun isConnected(configId: String): Boolean =
        sessions[configId]?.isConnected?.value == true

    suspend fun disconnect(configId: String) {
        Log.d(TAG, "Disconnecting: $configId")
        sessions.remove(configId)?.disconnect()
        if (activeConfigId == configId) activeConfigId = null
    }

    suspend fun disconnectAll() {
        Log.d(TAG, "Disconnecting all sessions")
        sessions.values.forEach { runCatching { it.disconnect() } }
        sessions.clear()
        activeConfigId = null
    }

    fun activeSessions(): List<String> = sessions.keys.toList()
}
