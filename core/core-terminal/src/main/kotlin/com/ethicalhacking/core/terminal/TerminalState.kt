package com.ethicalhacking.core.terminal

data class TerminalState(
    val connectionStatus: ConnectionStatus = ConnectionStatus.Disconnected,
    val outputLines: List<TerminalOutput> = emptyList(),
    val currentInput: String = "",
    val isExecuting: Boolean = false,
    val activeConfigId: String? = null,
    val shellOpen: Boolean = false,
)

sealed class ConnectionStatus {
    object Disconnected : ConnectionStatus()
    object Connecting : ConnectionStatus()
    data class Connected(val host: String, val username: String) : ConnectionStatus()
    data class Failed(val error: String) : ConnectionStatus()
    object Reconnecting : ConnectionStatus()
}

val ConnectionStatus.isConnected: Boolean
    get() = this is ConnectionStatus.Connected
