package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_002_terminal_basics

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_TERMINAL_BASICS: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why This Matters") {
        include(WhyBlock)
    }

    section("Core Concepts") {
        include(ConceptBlock)
        include(TheoryBlock)
    }

    section("Seeing It") {
        include(OutputBlock)
        include(TipBlock)
    }

    section("Wrap Up") {
        include(SummaryBlock)
    }
}
