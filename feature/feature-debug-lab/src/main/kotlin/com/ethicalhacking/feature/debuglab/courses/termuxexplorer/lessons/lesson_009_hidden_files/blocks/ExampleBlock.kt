package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ExampleBlock = LessonBlock.Example(
    id     = "tx09_example",
    label  = "ls vs ls -a — the difference",
    code   = "ls\nls -a",
    output = "downloads  scripts\n\n.  ..  .bashrc  .profile  .ssh  downloads  scripts",
)
