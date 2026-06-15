package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx10_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "cd changes your working directory — confirm with pwd after",
        "cd /path uses an absolute path (works from anywhere)",
        "cd .. moves up to the parent directory",
        "cd ~ or cd alone returns you to your home directory",
        "cd - returns to the directory you were in before the last cd",
        "cd produces no output on success — silence means it worked",
    ),
)
