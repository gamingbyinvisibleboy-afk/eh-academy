package com.ethicalhacking.feature.challenges

data class Challenge(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val type: Type,
    val targetCount: Int,
    val currentCount: Int = 0,
    val xpReward: Int,
    val expiresAt: Long,       // epoch ms — daily resets at midnight, weekly on Monday
) {
    enum class Type { DAILY, WEEKLY }
    val isComplete: Boolean get() = currentCount >= targetCount
    val progress: Float get() = (currentCount.toFloat() / targetCount).coerceIn(0f, 1f)
    val isExpired: Boolean get() = System.currentTimeMillis() > expiresAt
}

data class ChallengesState(
    val daily: List<Challenge> = emptyList(),
    val weekly: List<Challenge> = emptyList(),
    val completedTodayXp: Int = 0,
)

// Template definitions — WorkManager resets these each day/week with fresh targets
object ChallengeTemplates {
    val DAILY = listOf(
        Triple("daily_lesson",     "Complete {n} lesson(s)",         "📚"),
        Triple("daily_drill",      "Complete {n} command drill(s)",  "⌨️"),
        Triple("daily_quiz",       "Pass {n} quiz question(s)",      "🎯"),
        Triple("daily_streak",     "Keep your streak alive today",   "🔥"),
    )
    val WEEKLY = listOf(
        Triple("weekly_lessons",   "Complete {n} lessons this week", "📖"),
        Triple("weekly_missions",  "Finish {n} mission(s)",         "🏴"),
        Triple("weekly_perfect",   "Score 100% on {n} quiz(zes)",   "💯"),
        Triple("weekly_review",    "Review {n} weak spot(s)",       "🔁"),
        Triple("weekly_xp",        "Earn {n} XP this week",         "⚡"),
    )
}
