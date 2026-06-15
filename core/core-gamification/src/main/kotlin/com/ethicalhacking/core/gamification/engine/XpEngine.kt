package com.ethicalhacking.core.gamification.engine

import com.ethicalhacking.core.gamification.model.XpEvent
import com.ethicalhacking.core.gamification.repository.GamificationRepository

class XpEngine(private val repo: GamificationRepository) {

    suspend fun onLessonComplete(isFirstToday: Boolean, streakDays: Int, todayDate: String) {
        repo.addXp(XpEvent.LESSON_COMPLETE)
        if (isFirstToday) repo.addXp(XpEvent.FIRST_LESSON_OF_DAY)
        if (streakDays > 0 && streakDays % 7 == 0) repo.addXp(XpEvent.STREAK_BONUS)
        repo.updateStreak(todayDate)
    }

    suspend fun onQuizComplete(score: Int, total: Int) {
        if (score == total) repo.addXp(XpEvent.QUIZ_PERFECT)
        else if (score >= total * 0.7) repo.addXp(XpEvent.QUIZ_PASS)
    }

    suspend fun onCourseComplete(courseId: String) {
        repo.addXp(XpEvent.COURSE_COMPLETE)
        repo.awardBadge("${courseId}_complete")
    }

    suspend fun onNoteWritten() = repo.addXp(XpEvent.NOTE_WRITTEN)
    suspend fun onBookmarkAdded() = repo.addXp(XpEvent.BOOKMARK_ADDED)
}
