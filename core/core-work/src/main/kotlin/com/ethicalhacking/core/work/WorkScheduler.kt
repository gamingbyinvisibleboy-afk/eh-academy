package com.ethicalhacking.core.work

import android.content.Context
import androidx.work.*
import java.util.Calendar
import java.util.concurrent.TimeUnit

object WorkScheduler {

    fun scheduleStreakReminder(context: Context, hourOfDay: Int = 20) {
        val delay = minutesUntilHour(hourOfDay)
        val request = PeriodicWorkRequestBuilder<StreakReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .setConstraints(Constraints.Builder().build())
            .addTag("streak_reminder")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "streak_reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun scheduleLeagueReset(context: Context) {
        val delay = minutesUntilNextMonday()
        val request = PeriodicWorkRequestBuilder<LeagueResetWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .addTag("league_reset")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "league_reset",
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun scheduleDailyChallengeReset(context: Context) {
        val delay = minutesUntilHour(0)  // midnight
        val request = PeriodicWorkRequestBuilder<DailyChallengeWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .addTag("daily_challenge_reset")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "daily_challenge_reset",
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun cancelAll(context: Context) = WorkManager.getInstance(context).cancelAllWork()

    private fun minutesUntilHour(hour: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return (target.timeInMillis - now.timeInMillis) / 60_000L
    }

    private fun minutesUntilNextMonday(): Long {
        val now = Calendar.getInstance()
        val monday = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (!after(now)) add(Calendar.WEEK_OF_YEAR, 1)
        }
        return (monday.timeInMillis - now.timeInMillis) / 60_000L
    }
}
