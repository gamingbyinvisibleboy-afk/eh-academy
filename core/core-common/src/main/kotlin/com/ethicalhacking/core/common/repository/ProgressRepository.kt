package com.ethicalhacking.core.common.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "course_progress")

class ProgressRepository(private val context: Context) {

    private fun key(courseId: String) = stringSetPreferencesKey("completed_$courseId")

    fun completedLessons(courseId: String): Flow<Set<String>> =
        context.dataStore.data.map { it[key(courseId)] ?: emptySet() }

    suspend fun markComplete(courseId: String, lessonId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[key(courseId)] ?: emptySet()
            prefs[key(courseId)] = current + lessonId
        }
    }

    suspend fun markIncomplete(courseId: String, lessonId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[key(courseId)] ?: emptySet()
            prefs[key(courseId)] = current - lessonId
        }
    }

    suspend fun resetCourse(courseId: String) {
        context.dataStore.edit { it.remove(key(courseId)) }
    }
}
