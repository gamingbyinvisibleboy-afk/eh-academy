package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val TipBlock = LessonBlock.Tip(
    id   = "tx04_tip",
    text = "Always read error messages completely — they name exactly what went wrong. \"command not found\" means a typo or missing package. \"permission denied\" means you need different access. The error message is the debugging hint.",
)
