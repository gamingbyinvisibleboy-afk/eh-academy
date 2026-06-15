package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_006_getting_help

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id                     = "tx06_cmd",
    prompt                 = "Ask pwd to explain itself.",
    command                = "pwd --help",
    expectedOutputContains = listOf("pwd"),
    hint                   = "Type: pwd --help",
    isRequired             = true,
    alternateCommands      = listOf("help pwd", "pwd -h"),
    onSuccess              = FlowAction.NextBlock,
    onFailure              = FlowAction.ShowHint,
)
