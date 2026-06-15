package com.ethicalhacking.feature.path

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PathViewModel : ViewModel() {
    private val _state = MutableStateFlow(PathState())
    val state: StateFlow<PathState> = _state
    // TODO: inject GamificationRepository + CourseRegistry to load real data
}
