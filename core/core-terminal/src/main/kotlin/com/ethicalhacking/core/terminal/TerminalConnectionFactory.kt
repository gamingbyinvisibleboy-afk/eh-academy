package com.ethicalhacking.core.terminal

// ── Factory interface — one per ConnectionType ─────────────────────────────
interface TerminalConnectionFactory {
    val supportedType: ConnectionType
    fun create(config: ConnectionConfig): TerminalConnection
}

// ── Registry — register factories at startup, create connections anywhere ──
// To add a new backend (Docker, WebSocket, CloudLab):
//   1. Add value to ConnectionType enum
//   2. Add ConnectionConfig subclass
//   3. Implement TerminalConnectionFactory + TerminalConnection
//   4. Call TerminalConnectionRegistry.register(YourFactory()) in Application.onCreate
object TerminalConnectionRegistry {
    private val factories = mutableListOf<TerminalConnectionFactory>()

    fun register(vararg f: TerminalConnectionFactory) {
        factories.addAll(f.toList())
    }

    fun create(config: ConnectionConfig): TerminalConnection =
        factories.firstOrNull { it.supportedType == config.type }
            ?.create(config)
            ?: error("No factory registered for type ${config.type}. Register one in Application.onCreate.")

    fun supportedTypes(): List<ConnectionType> = factories.map { it.supportedType }.distinct()

    fun isSupported(type: ConnectionType): Boolean = factories.any { it.supportedType == type }
}
