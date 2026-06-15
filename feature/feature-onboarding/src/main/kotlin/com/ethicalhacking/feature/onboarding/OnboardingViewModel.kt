package com.ethicalhacking.feature.onboarding

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class OnboardingViewModel : ViewModel() {
    private val _page = MutableStateFlow(0)
    val page: StateFlow<Int> = _page

    private val _goal = MutableStateFlow(DailyGoalOption.REGULAR)
    val goal: StateFlow<DailyGoalOption> = _goal

    private val _placementScore = MutableStateFlow(0)
    val placementScore: StateFlow<Int> = _placementScore

    private val _placement = MutableStateFlow(PlacementState())
    val placement: StateFlow<PlacementState> = _placement

    fun nextPage() { _page.value = (_page.value + 1).coerceAtMost(ONBOARDING_PAGES.size) }
    fun setGoal(option: DailyGoalOption) { _goal.value = option }
    fun addPlacementScore(pts: Int) { _placementScore.value += pts }

    fun placementSelect(index: Int) {
        _placement.value = _placement.value.copy(selected = index)
    }

    fun placementNext() {
        val s = _placement.value
        val q = s.questions.getOrNull(s.current) ?: return
        if (s.selected < 0) return
        val score = s.score + if (s.selected == q.correctIndex) 1 else 0
        if (s.current + 1 >= s.questions.size) {
            _placement.value = s.copy(score = score, finished = true)
            _placementScore.value = score
        } else {
            _placement.value = s.copy(current = s.current + 1, selected = -1, score = score)
        }
    }
    // TODO: persist goal to DailyGoalRepository, mark onboarding done in DataStore
}
