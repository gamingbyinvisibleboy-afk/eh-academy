package com.ethicalhacking.core.terminal

data class GlobalConnectionState(
    val status: ConnectionStatus = ConnectionStatus.Disconnected,
    val config: ConnectionConfig? = null,
    val uptimeMs: Long = 0L,
) {
    val host: String?
        get() = (config as? ConnectionConfig.Ssh)?.host

    val port: Int?
        get() = (config as? ConnectionConfig.Ssh)?.port

    val username: String?
        get() = (config as? ConnectionConfig.Ssh)?.username

    val connectionType: ConnectionType?
        get() = config?.type

    val displayAddress: String?
        get() = (config as? ConnectionConfig.Ssh)?.let { "${it.host}:${it.port}" }

    val displayName: String
        get() = (config as? ConnectionConfig.Ssh)?.let {
            if (it.isTermux) "Termux SSH" else it.name
        } ?: "Not connected"

    val uptimeFormatted: String
        get() {
            if (uptimeMs <= 0) return ""
            val totalSeconds = uptimeMs / 1000
            val h = totalSeconds / 3600
            val m = (totalSeconds % 3600) / 60
            val s = totalSeconds % 60
            return if (h > 0) "${h}h ${m}m ${s}s" else "${m}m ${s}s"
        }
}
