package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_002_terminal_basics

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val TipBlock = LessonBlock.Tip(
    id   = "tx02_tip",
    text = "If you see # instead of \$ at the prompt, you are running as root (administrator). In Termux you typically see \$ — which is the correct, safe starting state for learning.",
)
