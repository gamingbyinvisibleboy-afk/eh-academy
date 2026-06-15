package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_003_first_command

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_FIRST_COMMAND: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why pwd First") {
        include(WhyBlock)
        include(ConceptBlock)
    }

    section("See It First") {
        include(ExampleBlock)
    }

    section("Try It") {
        include(CommandBlock)
        include(HintBlock)
    }

    section("Wrap Up") {
        include(SummaryBlock)
    }
}
