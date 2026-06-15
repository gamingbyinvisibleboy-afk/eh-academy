package com.ethicalhacking.feature.debuglab

import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.TERMUX_EXPLORER_LESSONS
import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.LessonRegistry

/**
 * Engine-preview lessons shown in the Debug Lab (the lesson-validation surface).
 *
 * Sourced dynamically from [LessonRegistry] at access time, so EVERY registered
 * engine lesson shows here automatically — the legacy Termux Kotlin lessons AND
 * every data lesson auto-loaded from assets/lessons/ — with no hardcoded list and
 * no per-course dependency. Drop a JSON lesson in and it appears here to test.
 */
val NEW_LESSONS: List<Lesson>
    get() {
        val termuxIds = TERMUX_EXPLORER_LESSONS.map { it.id }.toSet()
        val dataLessons = LessonRegistry.all.filter { it.id !in termuxIds }
            .sortedBy { it.id }
        return TERMUX_EXPLORER_LESSONS + dataLessons
    }
