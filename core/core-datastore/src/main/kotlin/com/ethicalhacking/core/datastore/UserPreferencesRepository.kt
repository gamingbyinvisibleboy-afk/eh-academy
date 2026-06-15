package com.ethicalhacking.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsStore by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USERNAME              = stringPreferencesKey("username")
        val AVATAR_EMOJI          = stringPreferencesKey("avatar_emoji")
        val ONBOARDING_DONE       = booleanPreferencesKey("onboarding_done")
        val PLACEMENT_DONE        = booleanPreferencesKey("placement_done")
        val DAILY_GOAL_LESSONS    = intPreferencesKey("daily_goal_lessons")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val STREAK_REMINDER_HOUR  = intPreferencesKey("streak_reminder_hour")
        val DARK_THEME            = booleanPreferencesKey("dark_theme")
        val FONT_SIZE             = intPreferencesKey("font_size")
        val SOUND_ENABLED         = booleanPreferencesKey("sound_enabled")
        val XP_BOOST_EXPIRES_AT   = longPreferencesKey("xp_boost_expires_at")
        val ACTIVE_COURSE_ID      = stringPreferencesKey("active_course_id")
    }

    val preferences: Flow<UserPreferences> = context.userPrefsStore.data.map { prefs ->
        UserPreferences(
            username              = prefs[Keys.USERNAME] ?: "Hacker",
            avatarEmoji           = prefs[Keys.AVATAR_EMOJI] ?: "🐱‍💻",
            onboardingDone        = prefs[Keys.ONBOARDING_DONE] ?: false,
            placementDone         = prefs[Keys.PLACEMENT_DONE] ?: false,
            dailyGoalLessons      = prefs[Keys.DAILY_GOAL_LESSONS] ?: 3,
            notificationsEnabled  = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            streakReminderHour    = prefs[Keys.STREAK_REMINDER_HOUR] ?: 20,
            darkTheme             = prefs[Keys.DARK_THEME] ?: true,
            fontSize              = prefs[Keys.FONT_SIZE] ?: 1,
            soundEnabled          = prefs[Keys.SOUND_ENABLED] ?: true,
            xpBoostExpiresAt      = prefs[Keys.XP_BOOST_EXPIRES_AT] ?: 0L,
            activeCourseId        = prefs[Keys.ACTIVE_COURSE_ID] ?: "pentest",
        )
    }

    suspend fun update(block: suspend (UserPreferences) -> UserPreferences) {
        context.userPrefsStore.edit { prefs ->
            val current = UserPreferences(
                username = prefs[Keys.USERNAME] ?: "Hacker",
                avatarEmoji = prefs[Keys.AVATAR_EMOJI] ?: "🐱‍💻",
                onboardingDone = prefs[Keys.ONBOARDING_DONE] ?: false,
                placementDone = prefs[Keys.PLACEMENT_DONE] ?: false,
                dailyGoalLessons = prefs[Keys.DAILY_GOAL_LESSONS] ?: 3,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                streakReminderHour = prefs[Keys.STREAK_REMINDER_HOUR] ?: 20,
                darkTheme = prefs[Keys.DARK_THEME] ?: true,
                fontSize = prefs[Keys.FONT_SIZE] ?: 1,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                xpBoostExpiresAt = prefs[Keys.XP_BOOST_EXPIRES_AT] ?: 0L,
                activeCourseId   = prefs[Keys.ACTIVE_COURSE_ID] ?: "pentest",
            )
            val updated = block(current)
            prefs[Keys.USERNAME] = updated.username
            prefs[Keys.AVATAR_EMOJI] = updated.avatarEmoji
            prefs[Keys.ONBOARDING_DONE] = updated.onboardingDone
            prefs[Keys.PLACEMENT_DONE] = updated.placementDone
            prefs[Keys.DAILY_GOAL_LESSONS] = updated.dailyGoalLessons
            prefs[Keys.NOTIFICATIONS_ENABLED] = updated.notificationsEnabled
            prefs[Keys.STREAK_REMINDER_HOUR] = updated.streakReminderHour
            prefs[Keys.DARK_THEME] = updated.darkTheme
            prefs[Keys.FONT_SIZE] = updated.fontSize
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.XP_BOOST_EXPIRES_AT] = updated.xpBoostExpiresAt
            prefs[Keys.ACTIVE_COURSE_ID]    = updated.activeCourseId
        }
    }

    suspend fun markOnboardingDone() = update { it.copy(onboardingDone = true) }
    suspend fun markPlacementDone()  = update { it.copy(placementDone = true) }
    suspend fun setUsername(name: String) = update { it.copy(username = name) }
    suspend fun setAvatar(emoji: String)  = update { it.copy(avatarEmoji = emoji) }
    suspend fun setActiveCourse(id: String) = update { it.copy(activeCourseId = id) }
}
