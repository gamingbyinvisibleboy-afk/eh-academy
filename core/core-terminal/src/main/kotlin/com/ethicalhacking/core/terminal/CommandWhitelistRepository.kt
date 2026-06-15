package com.ethicalhacking.core.terminal

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.whitelistStore by preferencesDataStore("terminal_whitelist")

@Singleton
class CommandWhitelistRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val KEY_GLOBAL = stringSetPreferencesKey("global_allowed")
    private fun lessonKey(lessonId: String) = stringSetPreferencesKey("lesson_$lessonId")
    private fun lessonBlockKey(lessonId: String) = stringSetPreferencesKey("block_$lessonId")

    val globalAllowed: Flow<Set<String>> =
        context.whitelistStore.data.map { it[KEY_GLOBAL] ?: emptySet() }

    fun allowedForLesson(lessonId: String): Flow<Set<String>> =
        context.whitelistStore.data.map { it[lessonKey(lessonId)] ?: emptySet() }

    fun blockedForLesson(lessonId: String): Flow<Set<String>> =
        context.whitelistStore.data.map { it[lessonBlockKey(lessonId)] ?: emptySet() }

    suspend fun allowGlobal(command: String) {
        context.whitelistStore.edit { prefs ->
            prefs[KEY_GLOBAL] = (prefs[KEY_GLOBAL] ?: emptySet()) + command
        }
    }

    suspend fun blockForLesson(lessonId: String, command: String) {
        context.whitelistStore.edit { prefs ->
            prefs[lessonBlockKey(lessonId)] = (prefs[lessonBlockKey(lessonId)] ?: emptySet()) + command
        }
    }

    suspend fun clearLessonRules(lessonId: String) {
        context.whitelistStore.edit { prefs ->
            prefs.remove(lessonKey(lessonId))
            prefs.remove(lessonBlockKey(lessonId))
        }
    }
}
