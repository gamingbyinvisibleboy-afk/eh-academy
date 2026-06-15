package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx07_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "The working directory is where your terminal session is currently located",
        "pwd always returns the absolute path — the complete route from /",
        "Relative paths resolve from your current working directory",
        "Absolute paths start with / and work from anywhere",
        "Use cd ~ to return to your home directory any time you are lost",
    ),
)
