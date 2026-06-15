package com.ethicalhacking.core.billing.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ethicalhacking.core.billing.model.CourseAccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.billingStore by preferencesDataStore(name = "billing")

class BillingRepository(private val context: Context) {

    private val UNLOCKED_COURSES = stringSetPreferencesKey("unlocked_courses")

    // FREE courses that don't need purchase
    private val freeCourseIds = setOf("pentest", "network")

    val unlockedCourses: Flow<Set<String>> =
        context.billingStore.data.map { (it[UNLOCKED_COURSES] ?: emptySet()) + freeCourseIds }

    fun accessFor(courseId: String): Flow<CourseAccess> =
        unlockedCourses.map { unlocked ->
            when {
                courseId in freeCourseIds -> CourseAccess.FREE
                courseId in unlocked -> CourseAccess.UNLOCKED
                else -> CourseAccess.LOCKED
            }
        }

    suspend fun unlockCourse(courseId: String) {
        context.billingStore.edit { prefs ->
            val current = prefs[UNLOCKED_COURSES] ?: emptySet()
            prefs[UNLOCKED_COURSES] = current + courseId
        }
    }

    // For dev/testing: unlock all courses
    suspend fun unlockAll(allCourseIds: List<String>) {
        context.billingStore.edit { prefs ->
            prefs[UNLOCKED_COURSES] = allCourseIds.toSet()
        }
    }
}
