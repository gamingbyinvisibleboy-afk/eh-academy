package com.ethicalhacking.feature.drill

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.gamification.model.HeartsState
import com.ethicalhacking.core.gamification.repository.HeartsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrillViewModel(app: Application) : AndroidViewModel(app) {
    private val heartsRepo = HeartsRepository(app)

    private val _session = MutableStateFlow<DrillSession?>(null)
    val session: StateFlow<DrillSession?> = _session

    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input

    private val _feedback = MutableStateFlow<DrillResult?>(null)
    val feedback: StateFlow<DrillResult?> = _feedback

    /** Shared heart pool — same one the quiz/lessons use. A wrong command costs a
     *  heart; at 0 the drill blocks until hearts refill. */
    val hearts: StateFlow<HeartsState> = heartsRepo.heartsState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HeartsState())

    fun onInputChange(v: String) { _input.value = v }

    fun submit() {
        val s = _session.value ?: return
        if (hearts.value.isEmpty) return  // out of hearts → blocked
        val drill = s.drills.getOrNull(s.current) ?: return
        val trimmed = _input.value.trim()
        val correct = trimmed == drill.answer ||
            drill.acceptAlternatives.any { it == trimmed }
        if (!correct) viewModelScope.launch { heartsRepo.loseHeart() }  // wrong → lose a heart
        _feedback.value = DrillResult(drill.id, trimmed, correct, if (correct) drill.xpReward else 0)
    }

    fun next() {
        _input.value = ""
        _feedback.value = null
        _session.value = _session.value?.let {
            it.copy(current = it.current + 1, completed = it.current + 1 >= it.drills.size)
        }
    }

    fun loadDrills(drills: List<CommandDrill>) {
        _session.value = DrillSession(drills)
    }
}
