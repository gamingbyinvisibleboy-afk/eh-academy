package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val UsageBlock = LessonBlock.Usage(
    id          = "tx10_usage",
    description = "Navigate the filesystem using absolute paths, relative paths, or shortcuts.",
    syntax      = "cd /path/to/dir   # absolute path — always works\ncd ..             # go up one level to parent\ncd ~              # go to home directory\ncd                # go to home directory (no argument)\ncd -              # return to previous directory",
)
