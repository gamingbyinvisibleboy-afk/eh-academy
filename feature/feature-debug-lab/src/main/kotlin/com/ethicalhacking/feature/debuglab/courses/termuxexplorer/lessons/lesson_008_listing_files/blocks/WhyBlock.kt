package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_008_listing_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val WhyBlock = LessonBlock.Why(
    id      = "tx08_why",
    heading = "Why is ls the most-used command?",
    body    = "You cannot navigate a filesystem you cannot see. ls shows you what exists in any directory before you interact with it. Security professionals run ls in every directory they enter — it reveals files, permissions, timestamps, and structure that inform every subsequent decision.",
)
