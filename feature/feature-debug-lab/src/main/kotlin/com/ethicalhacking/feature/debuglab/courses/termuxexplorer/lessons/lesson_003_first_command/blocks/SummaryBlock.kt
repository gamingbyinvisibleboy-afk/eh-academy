package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_003_first_command

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx03_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "pwd prints your current working directory",
        "The output is an absolute path starting with /",
        "Your Termux home directory is /data/data/com.termux/files/home",
        "Run pwd any time you need to confirm where you are",
        "pwd is the first command to run in any unfamiliar terminal session",
    ),
)
