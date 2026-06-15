package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_001_what_is_termux

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_WHAT_IS_TERMUX: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Introduction") {
        include(WhyBlock)
        include(ConceptBlock)
    }

    section("Real World") {
        include(RealWorldBlock)
        include(TipBlock)
    }

    section("Wrap Up") {
        include(SummaryBlock)
    }
}
