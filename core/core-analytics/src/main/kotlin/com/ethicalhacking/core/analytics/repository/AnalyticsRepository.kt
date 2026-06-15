package com.ethicalhacking.core.analytics.repository

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepository @Inject constructor() {
    fun logEvent(name: String, params: Map<String, Any>) {
        Log.d("Analytics", "event=$name params=$params")
    }
}
