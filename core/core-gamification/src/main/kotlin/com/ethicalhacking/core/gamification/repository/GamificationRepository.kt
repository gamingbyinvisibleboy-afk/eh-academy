package com.ethicalhacking.core.gamification.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ethicalhacking.core.gamification.model.Badge
import com.ethicalhacking.core.gamification.model.Badges
import com.ethicalhacking.core.gamification.model.XpEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gamifyStore by preferencesDataStore(name = "gamification")

class GamificationRepository(private val context: Context) {

    private val TOTAL_XP      = intPreferencesKey("total_xp")
    private val STREAK_DAYS   = intPreferencesKey("streak_days")
    private val LAST_STUDY    = stringPreferencesKey("last_study_date")
    private val EARNED_BADGES = stringSetPreferencesKey("earned_badges")

    val totalXp: Flow<Int> = context.gamifyStore.data.map { it[TOTAL_XP] ?: 0 }
    val streakDays: Flow<Int> = context.gamifyStore.data.map { it[STREAK_DAYS] ?: 0 }
    val earnedBadgeIds: Flow<Set<String>> = context.gamifyStore.data.map { it[EARNED_BADGES] ?: emptySet() }
    val earnedBadges: Flow<List<Badge>> = earnedBadgeIds.map { ids -> ids.mapNotNull { Badges.forId(it) } }

    suspend fun addXp(event: XpEvent) {
        context.gamifyStore.edit { prefs ->
            prefs[TOTAL_XP] = (prefs[TOTAL_XP] ?: 0) + event.xp
        }
    }

    suspend fun awardBadge(badgeId: String) {
        context.gamifyStore.edit { prefs ->
            val current = prefs[EARNED_BADGES] ?: emptySet()
            if (badgeId !in current) {
                prefs[EARNED_BADGES] = current + badgeId
                val badge = Badges.forId(badgeId)
                if (badge != null) prefs[TOTAL_XP] = (prefs[TOTAL_XP] ?: 0) + badge.xpReward
            }
        }
    }

    suspend fun updateStreak(todayDate: String) {
        context.gamifyStore.edit { prefs ->
            val last = prefs[LAST_STUDY]
            val streak = prefs[STREAK_DAYS] ?: 0
            prefs[LAST_STUDY] = todayDate
            prefs[STREAK_DAYS] = when {
                last == null -> 1
                last == todayDate -> streak
                isYesterday(last, todayDate) -> streak + 1
                else -> 1
            }
        }
    }

    private fun isYesterday(last: String, today: String): Boolean {
        return try {
            val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
            val lastDate = fmt.parse(last) ?: return false
            val todayDate = fmt.parse(today) ?: return false
            val diff = todayDate.time - lastDate.time
            diff in 86_400_000L..172_799_999L
        } catch (e: Exception) { false }
    }
}
