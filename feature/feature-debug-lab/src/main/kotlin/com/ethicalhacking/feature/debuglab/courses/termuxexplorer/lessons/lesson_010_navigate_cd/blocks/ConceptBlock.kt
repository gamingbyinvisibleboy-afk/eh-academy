package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ConceptBlock = LessonBlock.Concept(
    id    = "tx10_concept",
    title = "What cd does",
    body  = "cd (change directory) changes your working directory. After cd, pwd will show the new location, and ls will show the new directory's contents.\n\ncd accepts:\n• Absolute paths: /tmp, /data/data/com.termux\n• Relative paths: ../parent, ./subdir\n• Shortcuts: ~ for home, - for the previous directory",
)
