package com.ethicalhacking.feature.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionRepository
import com.ethicalhacking.core.terminal.TerminalSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TerminalProfileViewModel @Inject constructor(
    private val connectionRepo: ConnectionRepository,
    private val sessionManager: TerminalSessionManager,
) : ViewModel() {

    val profiles: StateFlow<List<ConnectionConfig>> = connectionRepo.configs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val activeConfigId: StateFlow<String?> = connectionRepo.activeConfigId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun activateProfile(configId: String) {
        viewModelScope.launch { connectionRepo.setActive(configId) }
    }

    fun deleteProfile(configId: String) {
        viewModelScope.launch {
            sessionManager.disconnect(configId)
            connectionRepo.delete(configId)
        }
    }
}
