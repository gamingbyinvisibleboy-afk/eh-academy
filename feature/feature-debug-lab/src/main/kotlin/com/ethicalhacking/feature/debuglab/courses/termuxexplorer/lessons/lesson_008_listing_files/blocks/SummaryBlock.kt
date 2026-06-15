package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_008_listing_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx08_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "ls lists files and folders in the current or specified directory",
        "ls -l shows long format: permissions, owner, size, and timestamp",
        "ls -a shows hidden files (files starting with .)",
        "ls -la combines both — the most informative form",
        "Run ls before doing anything in a directory you have not seen before",
    ),
)
