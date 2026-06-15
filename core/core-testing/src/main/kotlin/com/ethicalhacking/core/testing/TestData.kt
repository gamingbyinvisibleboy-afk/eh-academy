package com.ethicalhacking.core.testing

object TestData {
    val sampleCourseId = "pentest"
    val sampleTopicId  = "topic_01"
    val sampleLessonId = "lesson_001"

    fun xpValues() = listOf(0, 100, 500, 1000, 2000, 5000, 10000)
    fun streakDays() = listOf(0, 1, 7, 30, 100, 365)
}
