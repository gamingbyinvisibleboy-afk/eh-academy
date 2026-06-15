package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.Lesson
import com.ethicalhacking.feature.lesson.engine.lesson

val LESSON_NAVIGATE_CD: Lesson = lesson(Metadata.ID, Metadata.TITLE) {
    xpReward            = Metadata.XP_REWARD
    estimatedMinutes    = Metadata.ESTIMATED_MINUTES
    tags                = Metadata.TAGS

    courseId            = Metadata.COURSE_ID
    stage               = Metadata.STAGE
    prerequisites       = Metadata.PREREQUISITES
    difficulty          = Metadata.DIFFICULTY
    isPublished         = true
    version             = 1

    section("Why cd") {
        include(WhyBlock)
        include(ConceptBlock)
    }

    section("How to Use It") {
        include(UsageBlock)
        include(ExampleTmpBlock)
        include(ExampleParentBlock)
        include(ExampleHomeBlock)
    }

    section("Try It") {
        include(CommandBlock)
        include(HintBlock)
    }

    section("Challenge") {
        include(ChallengeBlock)
    }

    section("Wrap Up") {
        include(SummaryBlock)
    }
}
