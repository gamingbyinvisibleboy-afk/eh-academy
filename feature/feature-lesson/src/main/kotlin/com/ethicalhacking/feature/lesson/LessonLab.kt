package com.ethicalhacking.feature.lesson

import com.ethicalhacking.core.lab.LabEnvironment
import com.ethicalhacking.core.lab.LabStep

/**
 * Describes the hands-on lab portion of a lesson.
 * Each lesson can have at most one LessonLab.
 */
data class LessonLab(
    val labId: String,
    val title: String,
    val description: String,
    val environment: LabEnvironment,
    val steps: List<LabStep>,
    val passingScorePercent: Int = 70,
    val timeLimitMinutes: Int? = null,
)
