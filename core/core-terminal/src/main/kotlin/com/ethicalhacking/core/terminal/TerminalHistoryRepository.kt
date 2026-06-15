package com.ethicalhacking.core.terminal

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.historyStore by preferencesDataStore("terminal_history")

data class HistoryEntry(
    val command: String,
    val stdout: String,
    val stderr: String,
    val exitCode: Int,
    val sessionId: String,
    val lessonId: String?,
    val courseId: String?,
    val timestampMs: Long,
    val durationMs: Long,
)

@Singleton
class TerminalHistoryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val gson = Gson()
    private val KEY_ALL = stringPreferencesKey("all_history")
    private fun sessionKey(id: String) = stringPreferencesKey("session_$id")

    val allHistory: Flow<List<HistoryEntry>> = context.historyStore.data.map { prefs ->
        val json = prefs[KEY_ALL] ?: return@map emptyList()
        val type = object : TypeToken<List<HistoryEntry>>() {}.type
        gson.fromJson<List<HistoryEntry>>(json, type) ?: emptyList()
    }

    fun historyForSession(sessionId: String): Flow<List<HistoryEntry>> =
        context.historyStore.data.map { prefs ->
            val json = prefs[sessionKey(sessionId)] ?: return@map emptyList()
            val type = object : TypeToken<List<HistoryEntry>>() {}.type
            gson.fromJson<List<HistoryEntry>>(json, type) ?: emptyList()
        }

    suspend fun record(cmd: TerminalCommand, result: TerminalResult) {
        val entry = HistoryEntry(
            command = cmd.raw,
            stdout = result.stdout,
            stderr = result.stderr,
            exitCode = result.exitCode,
            sessionId = cmd.sessionId,
            lessonId = cmd.lessonId,
            courseId = cmd.courseId,
            timestampMs = cmd.timestampMs,
            durationMs = result.durationMs,
        )
        context.historyStore.edit { prefs ->
            val current: List<HistoryEntry> = allHistory.first()
            prefs[KEY_ALL] = gson.toJson((current + entry).takeLast(500))

            val sessionHistory: List<HistoryEntry> = historyForSession(cmd.sessionId).first()
            prefs[sessionKey(cmd.sessionId)] = gson.toJson(sessionHistory + entry)
        }
    }

    suspend fun clearAll() {
        context.historyStore.edit { it.clear() }
    }

    suspend fun clearSession(sessionId: String) {
        context.historyStore.edit { prefs -> prefs.remove(sessionKey(sessionId)) }
    }

    /** Unique commands typed by user — for autocomplete / history up/down. */
    suspend fun recentCommands(limit: Int = 50): List<String> =
        allHistory.first()
            .sortedByDescending { it.timestampMs }
            .map { it.command }
            .distinct()
            .take(limit)
}
