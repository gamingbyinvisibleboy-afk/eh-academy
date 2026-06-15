package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_002_terminal_basics

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_understand_terminal"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Understanding the Terminal"
    const val XP_REWARD         = 5
    const val ESTIMATED_MINUTES = 3
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("terminal", "prompt", "shell", "basics")
    val PREREQUISITES           = listOf("tx_what_is_termux")
    const val STAGE             = "termux-basics"
}
