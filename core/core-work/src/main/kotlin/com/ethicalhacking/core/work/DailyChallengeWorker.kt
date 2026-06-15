package com.ethicalhacking.core.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class DailyChallengeWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // TODO: generate new daily challenges for today, persist to DataStore
        // Template: pick 3 random daily challenge templates, assign random targets
        // Notify user: "New daily challenges available!"
        return Result.success()
    }
}
