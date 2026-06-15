package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_005_running_safely

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val WarningBlock = LessonBlock.Warning(
    id   = "tx05_warning",
    text = "Never run a command you do not understand. The following commands can cause immediate, irreversible damage:\n\n• rm -rf / or rm -rf ~ — deletes everything\n• chmod -R 777 / — breaks all file permissions\n• Any script from the internet that you have not read in full\n\nIf someone sends you a 'fix' or 'speed boost' command, look it up before running it.",
)
