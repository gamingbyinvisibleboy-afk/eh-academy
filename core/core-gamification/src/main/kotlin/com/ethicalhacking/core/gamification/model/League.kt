package com.ethicalhacking.core.gamification.model

enum class League(
    val label: String,
    val color: Long,
    val weeklyXpThreshold: Int,   // XP needed this week to be IN this league
) {
    BRONZE  ("Bronze",   0xFFCD7F32L, 0),
    SILVER  ("Silver",   0xFFC0C0C0L, 100),
    GOLD    ("Gold",     0xFFFFD700L, 300),
    PLATINUM("Platinum", 0xFF00D4FFL, 700),
    DIAMOND ("Diamond",  0xFF00FF88L, 1500),
    ;

    companion object {
        fun forWeeklyXp(xp: Int): League =
            entries.lastOrNull { xp >= it.weeklyXpThreshold } ?: BRONZE
    }
}

data class LeagueStanding(
    val userId: String,
    val displayName: String,
    val weeklyXp: Int,
    val league: League,
    val rank: Int,
)
