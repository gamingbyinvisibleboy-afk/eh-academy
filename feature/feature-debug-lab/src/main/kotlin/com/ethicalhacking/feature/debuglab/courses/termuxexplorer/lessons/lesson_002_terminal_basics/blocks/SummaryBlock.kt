package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_002_terminal_basics

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx02_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "The \$ prompt means the shell is ready for your input",
        "The prompt disappears while a command is running",
        "The terminal is an input → process → output conversation",
        "\$ means regular user, # means root — you should see \$ in Termux",
        "Press Enter to submit a command",
    ),
)
