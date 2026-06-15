package com.ethicalhacking.feature.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionRepository
import com.ethicalhacking.core.terminal.SshAuthMethod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ConnectionFormState(
    val name: String = "",
    val host: String = "",
    val port: String = "22",
    val username: String = "",
    val password: String = "",
    val usePrivateKey: Boolean = false,
    val privateKeyContent: String = "",
    val privateKeyPassphrase: String = "",
    val keepAliveSeconds: String = "30",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null,
) {
    val isValid: Boolean
        get() = name.isNotBlank() && host.isNotBlank() && username.isNotBlank() &&
                port.toIntOrNull() != null &&
                (if (usePrivateKey) privateKeyContent.isNotBlank() else password.isNotBlank())
}

@HiltViewModel
class ConnectionSettingsViewModel @Inject constructor(
    private val connectionRepo: ConnectionRepository,
) : ViewModel() {

    private val _form = MutableStateFlow(ConnectionFormState())
    val form: StateFlow<ConnectionFormState> = _form.asStateFlow()

    private var editingId: String? = null

    fun loadExisting(configId: String) {
        viewModelScope.launch {
            val config = connectionRepo.getById(configId) as? ConnectionConfig.Ssh ?: return@launch
            editingId = configId
            _form.update {
                val (pass, key, keyPhrase, useKey) = when (val auth = config.authMethod) {
                    is SshAuthMethod.Password -> Quad(auth.password, "", "", false)
                    is SshAuthMethod.PrivateKey -> Quad("", auth.privateKeyContent, auth.passphrase ?: "", true)
                }
                it.copy(
                    name = config.name,
                    host = config.host,
                    port = config.port.toString(),
                    username = config.username,
                    password = pass,
                    usePrivateKey = useKey,
                    privateKeyContent = key,
                    privateKeyPassphrase = keyPhrase,
                    keepAliveSeconds = config.keepAliveIntervalSec.toString(),
                )
            }
        }
    }

    fun setName(v: String) = _form.update { it.copy(name = v, error = null) }
    fun setHost(v: String) = _form.update { it.copy(host = v, error = null) }
    fun setPort(v: String) = _form.update { it.copy(port = v, error = null) }
    fun setUsername(v: String) = _form.update { it.copy(username = v, error = null) }
    fun setPassword(v: String) = _form.update { it.copy(password = v, error = null) }
    fun setUsePrivateKey(v: Boolean) = _form.update { it.copy(usePrivateKey = v) }
    fun setPrivateKeyContent(v: String) = _form.update { it.copy(privateKeyContent = v) }
    fun setPrivateKeyPassphrase(v: String) = _form.update { it.copy(privateKeyPassphrase = v) }
    fun setKeepAlive(v: String) = _form.update { it.copy(keepAliveSeconds = v) }

    fun save(onDone: () -> Unit) {
        val f = _form.value
        if (!f.isValid) {
            _form.update { it.copy(error = "Please fill all required fields") }
            return
        }
        viewModelScope.launch {
            _form.update { it.copy(isSaving = true) }
            val authMethod = if (f.usePrivateKey) {
                SshAuthMethod.PrivateKey(f.privateKeyContent, f.privateKeyPassphrase)
            } else {
                SshAuthMethod.Password(f.password)
            }
            val config = ConnectionConfig.Ssh(
                id = editingId ?: UUID.randomUUID().toString(),
                name = f.name.trim(),
                host = f.host.trim(),
                port = f.port.toIntOrNull() ?: 22,
                username = f.username.trim(),
                authMethod = authMethod,
                keepAliveIntervalSec = f.keepAliveSeconds.toIntOrNull() ?: 30,
            )
            connectionRepo.save(config)
            _form.update { it.copy(isSaving = false, saveSuccess = true) }
            onDone()
        }
    }
}

private data class Quad(val a: String, val b: String, val c: String, val d: Boolean)
