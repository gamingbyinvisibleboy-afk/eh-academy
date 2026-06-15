package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_005_running_safely

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_RUNNING_SAFELY: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why Safety First") {
        include(WhyBlock)
        include(WarningBlock)
    }

    section("The Two-Second Check") {
        include(ConceptBlock)
        include(TipBlock)
    }

    section("Real World Context") {
        include(RealWorldBlock)
    }

    section("Wrap Up") {
        include(SummaryBlock)
    }
}
