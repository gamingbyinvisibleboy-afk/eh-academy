package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id                     = "tx07_cmd",
    prompt                 = "Confirm your current working directory.",
    command                = "pwd",
    expectedOutputContains = listOf("/"),
    hint                   = "Type: pwd",
    isRequired             = true,
    alternateCommands      = listOf("pwd -L", "pwd -P"),
    onSuccess              = FlowAction.NextBlock,
    onFailure              = FlowAction.ShowHint,
)
