package com.ethicalhacking.core.terminal

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionStore by preferencesDataStore("terminal_sessions")

// Persists which connection config was active so the app can reconnect on restart
@Singleton
class SessionPersistenceManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val connectionRepo: ConnectionRepository,
    private val sessionManager: TerminalSessionManager,
) {
    private val KEY_LAST_CONFIG = stringPreferencesKey("last_config_id")
    private val KEY_LAST_LESSON = stringPreferencesKey("last_lesson_id")

    suspend fun saveSession(configId: String, lessonId: String? = null) {
        context.sessionStore.edit { prefs ->
            prefs[KEY_LAST_CONFIG] = configId
            if (lessonId != null) prefs[KEY_LAST_LESSON] = lessonId
        }
    }

    suspend fun restoreSession(): RestoredSession? {
        val prefs = context.sessionStore.data.first()
        val configId = prefs[KEY_LAST_CONFIG] ?: return null
        val lessonId = prefs[KEY_LAST_LESSON]
        val config = connectionRepo.getById(configId) ?: return null
        return RestoredSession(config, lessonId)
    }

    suspend fun clearSession() {
        context.sessionStore.edit { it.clear() }
    }

    data class RestoredSession(
        val config: ConnectionConfig,
        val lastLessonId: String?,
    )
}
