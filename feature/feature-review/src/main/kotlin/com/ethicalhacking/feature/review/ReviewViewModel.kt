package com.ethicalhacking.feature.review

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ReviewViewModel : ViewModel() {
    private val _session = MutableStateFlow<ReviewSession?>(null)
    val session: StateFlow<ReviewSession?> = _session

    fun loadDueItems() {
        // TODO: query QuizResultDao for lessons scored < 80% or > 7 days ago
        // Build ReviewSession from those items
    }

    fun markCorrect(item: ReviewItem) {
        // TODO: update correctStreak, push due date out (SM-2 algorithm simplified)
        advance()
    }

    fun markWrong(item: ReviewItem) {
        // TODO: reset correctStreak, due tomorrow
        advance()
    }

    private fun advance() {
        val s = _session.value ?: return
        val next = s.current + 1
        _session.value = s.copy(current = next, completed = next >= s.items.size)
    }
}
