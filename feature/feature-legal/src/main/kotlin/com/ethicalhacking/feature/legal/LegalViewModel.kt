package com.ethicalhacking.feature.legal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LegalViewModel @Inject constructor(
    private val legalRepository: LegalRepository,
) : ViewModel() {

    private val _gdprState = MutableStateFlow<GdprState>(GdprState.Idle)
    val gdprState = _gdprState.asStateFlow()

    fun requestDataDeletion() {
        viewModelScope.launch {
            _gdprState.value = GdprState.Loading
            _gdprState.value = runCatching { legalRepository.deleteAccount() }
                .fold(onSuccess = { GdprState.Deleted }, onFailure = { GdprState.Error(it.message) })
        }
    }

    fun exportData() {
        viewModelScope.launch {
            _gdprState.value = GdprState.Loading
            _gdprState.value = runCatching { legalRepository.exportData() }
                .fold(onSuccess = { GdprState.Exported(it) }, onFailure = { GdprState.Error(it.message) })
        }
    }
}

sealed interface GdprState {
    data object Idle    : GdprState
    data object Loading : GdprState
    data object Deleted : GdprState
    data class Exported(val downloadUrl: String) : GdprState
    data class Error(val message: String?) : GdprState
}
