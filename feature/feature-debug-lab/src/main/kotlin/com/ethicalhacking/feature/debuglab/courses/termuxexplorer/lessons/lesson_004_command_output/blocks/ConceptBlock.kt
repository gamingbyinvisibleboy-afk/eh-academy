package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ConceptBlock = LessonBlock.Concept(
    id    = "tx04_concept",
    title = "Standard output and standard error",
    body  = "Commands communicate through two channels:\n\nStandard output (stdout) — the normal result. When pwd prints a path, that is stdout.\n\nStandard error (stderr) — error messages. When a command fails, the error goes here. In the terminal, both appear on screen by default — but they can be separated when you need to.",
)
