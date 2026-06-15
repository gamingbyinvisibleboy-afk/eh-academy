package com.ethicalhacking.feature.stats

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class StatsViewModel : ViewModel() {
    private val _state = MutableStateFlow(StatsState())
    val state: StateFlow<StatsState> = _state
    // TODO: inject StudySessionDao, QuizResultDao, GamificationRepository
    // Aggregate into StatsState on init
}
