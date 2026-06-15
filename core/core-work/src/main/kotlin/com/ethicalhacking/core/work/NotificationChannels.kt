package com.ethicalhacking.core.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {
    const val STREAK     = "streak_channel"
    const val HEARTS     = "hearts_channel"
    const val LEAGUE     = "league_channel"
    const val CHALLENGES = "challenges_channel"

    fun createAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        listOf(
            NotificationChannel(STREAK,     "Streak Reminders",  NotificationManager.IMPORTANCE_HIGH)
                .apply { description = "Reminds you to study before your streak expires" },
            NotificationChannel(HEARTS,     "Heart Refills",     NotificationManager.IMPORTANCE_LOW)
                .apply { description = "Notifies you when your hearts are fully refilled" },
            NotificationChannel(LEAGUE,     "League Updates",    NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Weekly league results and promotions" },
            NotificationChannel(CHALLENGES, "Daily Challenges",  NotificationManager.IMPORTANCE_LOW)
                .apply { description = "New daily challenges available" },
        ).forEach { nm.createNotificationChannel(it) }
    }
}
