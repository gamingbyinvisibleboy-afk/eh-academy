package com.ethicalhacking.core.gamification.model

data class UserLevel(
    val level: Int,
    val title: String,
    val xpRequired: Int,
    val xpForNext: Int,
)

object LevelSystem {
    private val LEVELS = listOf(
        UserLevel(1,  "Script Kiddie",    0,     100),
        UserLevel(2,  "Hobbyist",         100,   250),
        UserLevel(3,  "Curious Hacker",   250,   500),
        UserLevel(4,  "Apprentice",       500,   900),
        UserLevel(5,  "Junior Pentester", 900,   1400),
        UserLevel(6,  "Bug Hunter",       1400,  2000),
        UserLevel(7,  "Red Teamer",       2000,  3000),
        UserLevel(8,  "Security Analyst", 3000,  4500),
        UserLevel(9,  "Expert Hacker",    4500,  6500),
        UserLevel(10, "Elite Operator",   6500,  Int.MAX_VALUE),
    )

    fun forXp(xp: Int): UserLevel = LEVELS.lastOrNull { xp >= it.xpRequired } ?: LEVELS.first()

    fun progressToNext(xp: Int): Float {
        val lvl = forXp(xp)
        if (lvl.xpForNext == Int.MAX_VALUE) return 1f
        val range = lvl.xpForNext - lvl.xpRequired
        val earned = xp - lvl.xpRequired
        return (earned.toFloat() / range).coerceIn(0f, 1f)
    }
}
