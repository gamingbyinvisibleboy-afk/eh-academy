package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_003_first_command

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ConceptBlock = LessonBlock.Concept(
    id    = "tx03_concept",
    title = "What pwd does",
    body  = "pwd stands for Print Working Directory. It outputs the absolute path of the directory your terminal session is currently in. An absolute path starts with / and shows the complete route from the filesystem root to your location.\n\nIn Termux, your starting location is usually:\n  /data/data/com.termux/files/home",
)
