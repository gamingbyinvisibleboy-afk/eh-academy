package com.ethicalhacking.feature.achievements

import androidx.lifecycle.ViewModel
import com.ethicalhacking.core.gamification.model.Badge
import com.ethicalhacking.core.gamification.model.Badges
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

data class AchievementItem(
    val badge: Badge,
    val earned: Boolean,
    val earnedAt: Long? = null,
)

data class AchievementsState(
    val items: List<AchievementItem> = emptyList(),
    val totalEarned: Int = 0,
    val totalXpFromBadges: Int = 0,
)

class AchievementsViewModel : ViewModel() {
    private val _state = MutableStateFlow(AchievementsState())
    val state: StateFlow<AchievementsState> = _state
    // TODO: inject GamificationRepository, map earned badge IDs to AchievementItem list
    // Sort: earned first (by earnedAt desc), then locked
}
