package com.ethicalhacking.core.datastore

data class UserPreferences(
    val username: String = "Hacker",
    val avatarEmoji: String = "🐱‍💻",
    val onboardingDone: Boolean = false,
    val placementDone: Boolean = false,
    val dailyGoalLessons: Int = 3,
    val notificationsEnabled: Boolean = true,
    val streakReminderHour: Int = 20,     // 8 PM local time
    val darkTheme: Boolean = true,
    val fontSize: Int = 1,                // 0=small 1=medium 2=large
    val soundEnabled: Boolean = true,
    val xpBoostExpiresAt: Long = 0L,      // epoch ms — 0 = no boost active
    val activeCourseId: String = "pentest",
)
