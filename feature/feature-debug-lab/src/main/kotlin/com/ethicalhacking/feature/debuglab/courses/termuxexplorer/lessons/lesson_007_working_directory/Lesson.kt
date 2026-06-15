package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_WORKING_DIRECTORY: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why Location Matters") {
        include(WhyBlock)
        include(ConceptBlock)
    }

    section("Paths Explained") {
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
