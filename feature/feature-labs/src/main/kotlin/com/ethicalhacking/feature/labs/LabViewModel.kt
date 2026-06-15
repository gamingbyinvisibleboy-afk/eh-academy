package com.ethicalhacking.feature.labs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.lab.LabEnvironment
import com.ethicalhacking.core.lab.LabResult
import com.ethicalhacking.core.lab.LabSession
import com.ethicalhacking.core.lab.LabState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LabEvent {
    data class LabStarted(val session: LabSession) : LabEvent()
    data class LabCompleted(val result: LabResult) : LabEvent()
    data class LabFailed(val reason: String) : LabEvent()
}

@HiltViewModel
class LabViewModel @Inject constructor(
    private val labRepo: LabRepository,
) : ViewModel() {

    val labState: StateFlow<LabState> = labRepo.labState
    val currentSession: StateFlow<LabSession?> = labRepo.currentSession

    private val _events = MutableSharedFlow<LabEvent>()
    val events: SharedFlow<LabEvent> = _events.asSharedFlow()

    fun startLab(environment: LabEnvironment, lessonId: String, courseId: String) {
        viewModelScope.launch {
            labRepo.startLab(environment, lessonId, courseId).fold(
                onSuccess = { session -> _events.emit(LabEvent.LabStarted(session)) },
                onFailure = { err -> _events.emit(LabEvent.LabFailed(err.message ?: "Unknown error")) },
            )
        }
    }

    fun completeLab() {
        viewModelScope.launch {
            val session = currentSession.value ?: return@launch
            val result = labRepo.completeLab(session)
            _events.emit(LabEvent.LabCompleted(result))
        }
    }

    fun teardown() {
        viewModelScope.launch {
            currentSession.value?.let { labRepo.teardown(it) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        teardown()
    }
}
