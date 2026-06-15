package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_006_getting_help

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_GETTING_HELP: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why Built-In Help") {
        include(WhyBlock)
        include(ConceptBlock)
    }

    section("How to Use It") {
        include(UsageBlock)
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
