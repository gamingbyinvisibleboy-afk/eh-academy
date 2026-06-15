package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val TheoryBlock = LessonBlock.Theory(
    id    = "tx09_theory",
    title = "The dot and dotdot entries",
    body  = "Every directory contains two special entries:\n\n  .   — the current directory itself\n  ..  — the parent directory\n\nThese always appear in ls -a output. They are not files — they are filesystem references. They allow commands like cd .. to navigate up without knowing the parent directory's name.",
)
