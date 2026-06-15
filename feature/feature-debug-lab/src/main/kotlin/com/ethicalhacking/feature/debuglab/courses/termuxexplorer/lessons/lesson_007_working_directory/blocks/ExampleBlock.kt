package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ExampleBlock = LessonBlock.Example(
    id     = "tx07_example",
    label  = "pwd from home directory",
    code   = "pwd",
    output = "/data/data/com.termux/files/home",
)
