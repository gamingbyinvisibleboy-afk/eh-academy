package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_HIDDEN_FILES: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why Hidden Files Matter") {
        include(WhyBlock)
        include(ConceptBlock)
    }

    section("Dot and Dotdot") {
        include(TheoryBlock)
        include(ExampleBlock)
    }

    section("Try It") {
        include(CommandBlock)
        include(TipBlock)
    }

    section("Wrap Up") {
        include(SummaryBlock)
    }
}
