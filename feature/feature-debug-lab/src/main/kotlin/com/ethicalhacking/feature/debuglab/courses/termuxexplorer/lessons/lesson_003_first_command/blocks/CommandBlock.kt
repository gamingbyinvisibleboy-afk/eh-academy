package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_003_first_command

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id                     = "tx03_cmd",
    prompt                 = "Run pwd to see your current location.",
    command                = "pwd",
    expectedOutputContains = listOf("/"),
    hint                   = "Type exactly: pwd — then press Enter",
    isRequired             = true,
    alternateCommands      = listOf("pwd -L", "pwd -P"),
    onSuccess              = FlowAction.NextBlock,
    onFailure              = FlowAction.ShowHint,
)
