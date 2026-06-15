package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_006_getting_help

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx06_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "<command> --help shows built-in documentation for any command",
        "Help output shows: what the command does, how to call it, and available flags",
        "Reading help is faster than searching the web for basic syntax",
        "Use --help before running any unfamiliar command",
        "man <command> gives the full reference manual (when installed)",
    ),
)
