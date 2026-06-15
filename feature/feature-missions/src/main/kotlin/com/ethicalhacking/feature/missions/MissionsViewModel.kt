package com.ethicalhacking.feature.missions

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MissionsViewModel : ViewModel() {
    private val _state = MutableStateFlow(MissionsState())
    val state: StateFlow<MissionsState> = _state

    fun startMission(mission: Mission) {
        _state.value = _state.value.copy(
            activeMission = mission, currentStep = 0, completed = false, xpEarned = 0,
        )
    }

    fun nextStep(choiceIndex: Int = -1) {
        val s = _state.value
        val mission = s.activeMission ?: return
        val step = mission.steps.getOrNull(s.currentStep) ?: return
        // Award the step's XP (full credit unless it's a graded step answered wrong).
        val graded = step.correctOption >= 0
        val earned = if (!graded || choiceIndex == step.correctOption) step.xpReward else 0
        val xp = s.xpEarned + earned
        val nextStep = s.currentStep + 1
        if (nextStep >= mission.steps.size) {
            // Mission complete — TODO: persist, award XP, badge
            _state.value = s.copy(
                completedIds = s.completedIds + mission.id,
                completed = true,
                xpEarned = xp,
            )
        } else {
            _state.value = s.copy(currentStep = nextStep, xpEarned = xp)
        }
    }
}
