package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val TheoryBlock = LessonBlock.Theory(
    id    = "tx04_theory",
    title = "Silence means success",
    body  = "Many Linux commands produce no output when they succeed. This is intentional — the Unix philosophy says a tool that does its job correctly should stay quiet. Output is reserved for results or errors.\n\nIf a command runs and returns the prompt with no output, that usually means it worked. If something goes wrong, you will see an error message.",
)
