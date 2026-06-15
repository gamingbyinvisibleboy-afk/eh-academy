package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ExampleTmpBlock = LessonBlock.Example(
    id     = "tx10_example_tmp",
    label  = "Navigate to /tmp",
    code   = "cd /tmp\npwd",
    output = "/tmp",
)

internal val ExampleParentBlock = LessonBlock.Example(
    id     = "tx10_example_parent",
    label  = "Go up one level",
    code   = "cd /data/data/com.termux\ncd ..\npwd",
    output = "/data/data",
)

internal val ExampleHomeBlock = LessonBlock.Example(
    id     = "tx10_example_home",
    label  = "Return home from anywhere",
    code   = "cd /tmp\ncd ~\npwd",
    output = "/data/data/com.termux/files/home",
)
