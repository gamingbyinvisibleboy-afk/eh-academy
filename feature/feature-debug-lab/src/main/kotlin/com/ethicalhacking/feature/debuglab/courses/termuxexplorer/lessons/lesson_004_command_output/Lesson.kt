package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_COMMAND_OUTPUT: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why Output Matters") {
        include(WhyBlock)
        include(ConceptBlock)
    }

    section("Output Types") {
        include(TheoryBlock)
        include(ExampleBasicBlock)
        include(ExampleErrorBlock)
    }

    section("Wrap Up") {
        include(TipBlock)
        include(SummaryBlock)
    }
}
