package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val TheoryBlock = LessonBlock.Theory(
    id    = "tx07_theory",
    title = "Absolute vs relative paths",
    body  = "An absolute path starts with / and describes the full route from the filesystem root:\n  /data/data/com.termux/files/home/myfile.txt\n\nA relative path describes the route from your current location:\n  myfile.txt          (in current directory)\n  ../other/file.txt   (in parent's sibling directory)\n\npwd always returns the absolute path — it is unambiguous regardless of where you are.",
)
