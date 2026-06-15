package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val CommandBlock = LessonBlock.CommandInput(
    id                     = "tx10_cmd",
    prompt                 = "Navigate to the /tmp directory.",
    command                = "cd /tmp",
    expectedOutputContains = emptyList(),
    hint                   = "Type: cd /tmp — cd produces no output on success",
    isRequired             = true,
    onSuccess              = FlowAction.NextBlock,
    onFailure              = FlowAction.ShowHint,
)
