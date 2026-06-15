package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_008_listing_files

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id                     = "tx08_cmd",
    prompt                 = "List the files in your current directory.",
    command                = "ls",
    expectedOutputContains = emptyList(),
    hint                   = "Type: ls — then press Enter",
    isRequired             = true,
    alternateCommands      = listOf("ls -1", "ls --color=never", "ls -la", "ls -l", "ls -a"),
    onSuccess              = FlowAction.NextBlock,
    onFailure              = FlowAction.ShowHint,
)
