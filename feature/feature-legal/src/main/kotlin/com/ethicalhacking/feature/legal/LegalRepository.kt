package com.ethicalhacking.feature.legal

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LegalRepository @Inject constructor() {
    suspend fun deleteAccount() {
        // TODO: wire to ApiService.deleteAccount() when server is live
        Log.d("Legal", "deleteAccount requested")
    }
    suspend fun exportData(): String {
        // TODO: wire to ApiService.requestDataExport() when server is live
        Log.d("Legal", "exportData requested")
        return ""
    }
}
