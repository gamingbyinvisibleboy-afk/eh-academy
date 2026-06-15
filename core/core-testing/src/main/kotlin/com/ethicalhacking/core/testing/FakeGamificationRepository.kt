package com.ethicalhacking.core.testing

import com.ethicalhacking.core.gamification.model.Badge
import com.ethicalhacking.core.gamification.model.XpEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeGamificationRepository {
    private val _xp = MutableStateFlow(0)
    private val _streak = MutableStateFlow(0)
    private val _badges = MutableStateFlow<Set<String>>(emptySet())

    val totalXp: Flow<Int> = _xp
    val streakDays: Flow<Int> = _streak
    val earnedBadgeIds: Flow<Set<String>> = _badges

    suspend fun addXp(event: XpEvent) { _xp.value += event.xp }
    suspend fun awardBadge(id: String) { _badges.value = _badges.value + id }
    suspend fun setXp(xp: Int) { _xp.value = xp }
    suspend fun setStreak(days: Int) { _streak.value = days }
    fun reset() { _xp.value = 0; _streak.value = 0; _badges.value = emptySet() }
}
