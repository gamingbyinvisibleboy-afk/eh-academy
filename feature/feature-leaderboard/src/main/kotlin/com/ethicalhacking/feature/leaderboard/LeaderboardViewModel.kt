package com.ethicalhacking.feature.leaderboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import kotlinx.coroutines.flow.*

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val xp: Int,
    val level: Int,
    val badge: String,
    val isCurrentUser: Boolean = false,
)

class LeaderboardViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GamificationRepository(app)

    // Simulated entries — in a real app these come from a backend
    private val dummyEntries = listOf(
        LeaderboardEntry(1, "0xPh4ntom",   9850, 10, "💎"),
        LeaderboardEntry(2, "n3tw0rk_w1z", 8200, 9,  "🌟"),
        LeaderboardEntry(3, "r3d_t3am_x",  7400, 9,  "🌟"),
        LeaderboardEntry(4, "CyberSurge",  6100, 8,  "⭐"),
        LeaderboardEntry(5, "ByteBreaker", 5800, 8,  "⭐"),
        LeaderboardEntry(6, "H4X_M4ster",  4900, 7,  "⭐"),
        LeaderboardEntry(7, "InvisibleBoy",4200, 7,  "⭐"),
        LeaderboardEntry(8, "CryptoNinja", 3700, 6,  "⭐"),
        LeaderboardEntry(9, "packetsniffer",3100, 6, "⭐"),
        LeaderboardEntry(10,"sqlm4ppr",    2800, 6,  "⭐"),
    )

    val entries: StateFlow<List<LeaderboardEntry>> = repo.totalXp.map { myXp ->
        val userEntry = LeaderboardEntry(
            rank = dummyEntries.indexOfFirst { myXp > it.xp }.let { if (it < 0) 11 else it + 1 },
            name = "You",
            xp = myXp,
            level = com.ethicalhacking.core.gamification.model.LevelSystem.forXp(myXp).level,
            badge = "🎯",
            isCurrentUser = true,
        )
        (dummyEntries + userEntry).sortedBy { it.xp }.reversed().mapIndexed { i, e -> e.copy(rank = i + 1) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), dummyEntries)
}
