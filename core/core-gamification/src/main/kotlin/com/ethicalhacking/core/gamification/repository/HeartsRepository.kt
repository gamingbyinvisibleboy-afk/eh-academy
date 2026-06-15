package com.ethicalhacking.core.gamification.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ethicalhacking.core.gamification.model.HEART_REFILL_MINUTES
import com.ethicalhacking.core.gamification.model.HeartsState
import com.ethicalhacking.core.gamification.model.MAX_HEARTS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.heartsStore by preferencesDataStore(name = "hearts")

class HeartsRepository(private val context: Context) {

    private val CURRENT  = intPreferencesKey("hearts_current")
    private val NEXT_AT  = longPreferencesKey("hearts_next_refill_at")

    val heartsState: Flow<HeartsState> = context.heartsStore.data.map { prefs ->
        val current = prefs[CURRENT] ?: MAX_HEARTS
        val nextAt  = prefs[NEXT_AT] ?: 0L
        // Auto-compute earned hearts since last check
        val now = System.currentTimeMillis()
        val earned = if (nextAt <= now && current < MAX_HEARTS) {
            val elapsedMins = (now - nextAt) / 60_000L
            ((elapsedMins / HEART_REFILL_MINUTES) + 1).toInt()
        } else 0
        val newCurrent = (current + earned).coerceAtMost(MAX_HEARTS)
        HeartsState(current = newCurrent, nextRefillAt = if (newCurrent >= MAX_HEARTS) 0L else nextAt)
    }

    suspend fun loseHeart() {
        context.heartsStore.edit { prefs ->
            val current = (prefs[CURRENT] ?: MAX_HEARTS) - 1
            prefs[CURRENT] = current.coerceAtLeast(0)
            if (prefs[NEXT_AT] == null || (prefs[NEXT_AT] ?: 0L) == 0L) {
                prefs[NEXT_AT] = System.currentTimeMillis() + HEART_REFILL_MINUTES * 60_000L
            }
        }
    }

    suspend fun refillAll() {
        context.heartsStore.edit { prefs ->
            prefs[CURRENT] = MAX_HEARTS
            prefs[NEXT_AT] = 0L
        }
    }
}
