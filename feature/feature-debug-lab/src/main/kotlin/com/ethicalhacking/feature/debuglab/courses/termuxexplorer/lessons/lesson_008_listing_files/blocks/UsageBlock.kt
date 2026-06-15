package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_008_listing_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val UsageBlock = LessonBlock.Usage(
    id          = "tx08_usage",
    description = "List files in the current directory or any path.",
    syntax      = "ls              # current directory\nls <path>       # specific directory\nls -l           # long format (permissions, size, date)\nls -a           # include hidden files (starting with .)\nls -la          # long format + hidden files (most useful)",
)
