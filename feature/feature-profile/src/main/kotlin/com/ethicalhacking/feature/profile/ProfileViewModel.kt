package com.ethicalhacking.feature.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.gamification.model.Badge
import com.ethicalhacking.core.gamification.model.LevelSystem
import com.ethicalhacking.core.gamification.model.UserLevel
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import kotlinx.coroutines.flow.*

data class ProfileState(
    val totalXp: Int = 0,
    val level: UserLevel = LevelSystem.forXp(0),
    val levelProgress: Float = 0f,
    val streakDays: Int = 0,
    val earnedBadges: List<Badge> = emptyList(),
    val userName: String = "Hacker",
)

class ProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GamificationRepository(app)

    val state: StateFlow<ProfileState> = combine(
        repo.totalXp,
        repo.streakDays,
        repo.earnedBadges,
    ) { xp, streak, badges ->
        ProfileState(
            totalXp = xp,
            level = LevelSystem.forXp(xp),
            levelProgress = LevelSystem.progressToNext(xp),
            streakDays = streak,
            earnedBadges = badges,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileState())
}
