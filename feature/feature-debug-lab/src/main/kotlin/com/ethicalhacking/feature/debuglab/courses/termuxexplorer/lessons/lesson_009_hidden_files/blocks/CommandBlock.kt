package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id                     = "tx09_cmd",
    prompt                 = "Show all files including hidden ones.",
    command                = "ls -a",
    expectedOutputContains = listOf(".."),
    hint                   = "Type: ls -a — the -a flag shows all files including dotfiles",
    isRequired             = true,
    alternateCommands      = listOf("ls --all", "ls -la", "ls -A", "ls -al"),
    onSuccess              = FlowAction.NextBlock,
    onFailure              = FlowAction.ShowHint,
)
