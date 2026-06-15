package com.ethicalhacking.core.gamification.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ethicalhacking.core.gamification.model.DailyGoal
import com.ethicalhacking.core.gamification.model.DailyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.goalStore by preferencesDataStore(name = "daily_goal")

class DailyGoalRepository(private val context: Context) {

    private val GOAL_LESSONS   = intPreferencesKey("goal_lessons")
    private val TODAY_COUNT    = intPreferencesKey("today_count")
    private val TODAY_DATE     = stringPreferencesKey("today_date")

    private fun todayStr() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val dailyProgress: Flow<DailyProgress> = context.goalStore.data.map { prefs ->
        val goal = DailyGoal.fromLessons(prefs[GOAL_LESSONS] ?: 3)
        val storedDate = prefs[TODAY_DATE] ?: ""
        val today = todayStr()
        val count = if (storedDate == today) prefs[TODAY_COUNT] ?: 0 else 0
        DailyProgress(today, count, goal)
    }

    suspend fun setGoal(goal: DailyGoal) {
        context.goalStore.edit { it[GOAL_LESSONS] = goal.lessonsTarget }
    }

    suspend fun incrementToday() {
        context.goalStore.edit { prefs ->
            val today = todayStr()
            val stored = prefs[TODAY_DATE] ?: ""
            if (stored != today) {
                prefs[TODAY_DATE] = today
                prefs[TODAY_COUNT] = 1
            } else {
                prefs[TODAY_COUNT] = (prefs[TODAY_COUNT] ?: 0) + 1
            }
        }
    }
}
