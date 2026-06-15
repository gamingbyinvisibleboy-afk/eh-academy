package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_006_getting_help

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val UsageBlock = LessonBlock.Usage(
    id          = "tx06_usage",
    description = "Ask any command to explain itself.",
    syntax      = "<command> --help    # show help for any command\n<command> -h        # short form, works on some commands\nman <command>       # full manual page (if installed)",
)
