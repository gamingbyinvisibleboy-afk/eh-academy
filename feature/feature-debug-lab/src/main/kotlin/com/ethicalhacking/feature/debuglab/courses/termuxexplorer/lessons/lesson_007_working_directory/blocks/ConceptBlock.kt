package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ConceptBlock = LessonBlock.Concept(
    id    = "tx07_concept",
    title = "What the working directory is",
    body  = "The working directory is the folder your terminal session is currently located in. Every relative path you use — like ../backup or ./file.txt — resolves from here. The absolute path (from pwd) always shows the complete route from the filesystem root to your current location.",
)
