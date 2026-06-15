package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx04_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "Commands communicate via stdout (normal output) and stderr (errors)",
        "No output after a command usually means it succeeded",
        "Error messages tell you exactly what went wrong — read them",
        "\"command not found\" means a typo or uninstalled package",
        "\"permission denied\" means you need different access rights",
    ),
)
