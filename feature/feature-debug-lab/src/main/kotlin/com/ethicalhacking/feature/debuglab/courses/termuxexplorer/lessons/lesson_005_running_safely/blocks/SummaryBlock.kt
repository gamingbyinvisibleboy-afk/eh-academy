package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_005_running_safely

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx05_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "The terminal has no undo — deleted files are gone immediately",
        "Never run a command you cannot explain to someone else",
        "rm -rf, chmod -R 777, and piped scripts from the internet are high-risk",
        "Ask: what does this do? what will it affect? is it reversible?",
        "Security professionals look up commands before running them in production — always",
    ),
)
