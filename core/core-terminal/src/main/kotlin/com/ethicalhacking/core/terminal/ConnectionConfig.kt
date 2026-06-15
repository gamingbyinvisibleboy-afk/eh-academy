package com.ethicalhacking.core.terminal

import java.util.UUID

// ── Connection types ────────────────────────────────────────────────────────
// Add new enum values here to extend with Docker, CloudLab, WebSocket, etc.
enum class ConnectionType(val displayName: String) {
    SSH("SSH / Termux"),
    // DOCKER("Docker Container"),      // future
    // WEBSOCKET("WebSocket Terminal"), // future
    // CLOUD_LAB("Cloud Lab"),          // future
    // VPS("VPS Instance"),             // future
}

// ── Auth methods (SSH-specific, but pattern reusable) ──────────────────────
sealed class SshAuthMethod {
    data class Password(val password: String) : SshAuthMethod()
    data class PrivateKey(
        val privateKeyContent: String,
        val passphrase: String = "",
    ) : SshAuthMethod()
}

// ── Connection config sealed class — extend with new subtypes ──────────────
sealed class ConnectionConfig {
    abstract val id: String
    abstract val name: String
    abstract val type: ConnectionType

    /** SSH to any host: Termux (localhost:8022), laptop, VPS — same class */
    data class Ssh(
        override val id: String = UUID.randomUUID().toString(),
        override val name: String,
        val host: String,
        val port: Int = 22,
        val username: String,
        val authMethod: SshAuthMethod,
        val keepAliveIntervalSec: Int = 30,
        val connectTimeoutMs: Int = 15_000,
    ) : ConnectionConfig() {
        override val type = ConnectionType.SSH

        val isTermux: Boolean get() = host == "localhost" || host == "127.0.0.1"
        val displayHost: String get() = if (isTermux) "Termux (this device)" else "$host:$port"
    }

    // Future stubs — add implementations in ssh/ or docker/ sub-packages
    // data class Docker(...) : ConnectionConfig()
    // data class WebSocket(...) : ConnectionConfig()
    // data class CloudLab(...) : ConnectionConfig()
}

// ── DTO for DataStore JSON serialization ───────────────────────────────────
data class ConnectionConfigDto(
    val id: String,
    val name: String,
    val type: String,           // ConnectionType.name
    val host: String = "",
    val port: Int = 22,
    val username: String = "",
    val authType: String = "password",  // "password" | "key"
    val password: String = "",
    val privateKey: String = "",
    val passphrase: String = "",
    val keepAliveIntervalSec: Int = 30,
    val connectTimeoutMs: Int = 15_000,
) {
    fun toConfig(): ConnectionConfig? = when (type) {
        ConnectionType.SSH.name -> ConnectionConfig.Ssh(
            id = id,
            name = name,
            host = host,
            port = port,
            username = username,
            authMethod = if (authType == "key")
                SshAuthMethod.PrivateKey(privateKey, passphrase)
            else
                SshAuthMethod.Password(password),
            keepAliveIntervalSec = keepAliveIntervalSec,
            connectTimeoutMs = connectTimeoutMs,
        )
        else -> null
    }

    companion object {
        fun from(config: ConnectionConfig): ConnectionConfigDto = when (config) {
            is ConnectionConfig.Ssh -> ConnectionConfigDto(
                id = config.id,
                name = config.name,
                type = ConnectionType.SSH.name,
                host = config.host,
                port = config.port,
                username = config.username,
                authType = if (config.authMethod is SshAuthMethod.PrivateKey) "key" else "password",
                password = (config.authMethod as? SshAuthMethod.Password)?.password ?: "",
                privateKey = (config.authMethod as? SshAuthMethod.PrivateKey)?.privateKeyContent ?: "",
                passphrase = (config.authMethod as? SshAuthMethod.PrivateKey)?.passphrase ?: "",
                keepAliveIntervalSec = config.keepAliveIntervalSec,
                connectTimeoutMs = config.connectTimeoutMs,
            )
        }
    }
}
