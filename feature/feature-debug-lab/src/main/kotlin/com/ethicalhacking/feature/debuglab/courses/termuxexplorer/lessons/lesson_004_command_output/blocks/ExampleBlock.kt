package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ExampleBasicBlock = LessonBlock.Example(
    id     = "tx04_example_success",
    label  = "Successful command with output",
    code   = "pwd",
    output = "/data/data/com.termux/files/home",
)

internal val ExampleErrorBlock = LessonBlock.Example(
    id     = "tx04_example_error",
    label  = "Command not found error",
    code   = "pwd",
    output = "bash: pwd: command not found",
)
