package com.ethicalhacking.core.gamification.model

data class StreakFreezeState(
    val available: Int = 0,    // number of streak freezes in inventory
    val usedToday: Boolean = false,
)
