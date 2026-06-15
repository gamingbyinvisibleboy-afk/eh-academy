package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_006_getting_help

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ExampleBlock = LessonBlock.Example(
    id     = "tx06_example",
    label  = "pwd --help output",
    code   = "pwd --help",
    output = "pwd: pwd [-LP]\n    Print the name of the current working directory.\n\n    Options:\n      -L    print the value of \$PWD if it names the current working\n            directory\n      -P    print the physical directory, without any symbolic links",
)
