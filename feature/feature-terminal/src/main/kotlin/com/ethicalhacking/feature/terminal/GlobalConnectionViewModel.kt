package com.ethicalhacking.feature.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionRepository
import com.ethicalhacking.core.terminal.ConnectionStatusManager
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.terminal.SshAuthMethod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ConnectionFormData(
    val name: String = "My Connection",
    val host: String = "",
    val port: String = "22",
    val username: String = "",
    val password: String = "",
    val isConnecting: Boolean = false,
    val errorMessage: String? = null,
) {
    val isValid: Boolean
        get() = host.isNotBlank() && username.isNotBlank() && password.isNotBlank() &&
                port.toIntOrNull() != null
}

/** Activity-scoped ViewModel: drives the global connection chip + bottom sheet. */
@HiltViewModel
class GlobalConnectionViewModel @Inject constructor(
    private val statusManager: ConnectionStatusManager,
    private val connectionRepo: ConnectionRepository,
) : ViewModel() {

    val connectionState: StateFlow<GlobalConnectionState> = statusManager.state
        .stateIn(viewModelScope, SharingStarted.Eagerly, GlobalConnectionState())

    private val _form = MutableStateFlow(ConnectionFormData())
    val form: StateFlow<ConnectionFormData> = _form.asStateFlow()

    val savedProfiles: StateFlow<List<ConnectionConfig>> = connectionRepo.configs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setName(v: String)     = _form.update { it.copy(name = v, errorMessage = null) }
    fun setHost(v: String)     = _form.update { it.copy(host = v, errorMessage = null) }
    fun setPort(v: String)     = _form.update { it.copy(port = v, errorMessage = null) }
    fun setUsername(v: String) = _form.update { it.copy(username = v, errorMessage = null) }
    fun setPassword(v: String) = _form.update { it.copy(password = v, errorMessage = null) }

    /** Pre-fill form from an existing saved profile. */
    fun loadProfile(config: ConnectionConfig) {
        if (config !is ConnectionConfig.Ssh) return
        _form.update {
            it.copy(
                name = config.name,
                host = config.host,
                port = config.port.toString(),
                username = config.username,
                password = (config.authMethod as? SshAuthMethod.Password)?.password ?: "",
                errorMessage = null,
            )
        }
    }

    /** Pre-fill Termux quick preset. */
    fun fillTermux() {
        _form.update {
            it.copy(
                name = "Termux",
                host = "127.0.0.1",
                port = "8022",
                username = "u0_a0",
                errorMessage = null,
            )
        }
    }

    fun connect() {
        val f = _form.value
        if (!f.isValid) {
            _form.update { it.copy(errorMessage = "Please fill host, port, username and password") }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(isConnecting = true, errorMessage = null) }
            runCatching {
                val config = ConnectionConfig.Ssh(
                    id = UUID.randomUUID().toString(),
                    name = f.name.ifBlank { "${f.host}:${f.port}" },
                    host = f.host.trim(),
                    port = f.port.toIntOrNull() ?: 22,
                    username = f.username.trim(),
                    authMethod = SshAuthMethod.Password(f.password),
                )
                statusManager.connect(config)
            }
                .getOrElse { err -> Result.failure<Unit>(err) }
                .onFailure { err ->
                    _form.update { it.copy(errorMessage = err.message ?: "Connection failed") }
                }
            _form.update { it.copy(isConnecting = false) }
        }
    }

    fun disconnect() {
        viewModelScope.launch { statusManager.disconnect() }
    }
}
