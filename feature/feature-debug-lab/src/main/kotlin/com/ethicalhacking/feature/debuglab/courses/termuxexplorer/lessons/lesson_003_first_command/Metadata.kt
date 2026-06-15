package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_003_first_command

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_first_command_pwd"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Your First Command"
    const val XP_REWARD         = 15
    const val ESTIMATED_MINUTES = 4
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("pwd", "first-command", "terminal", "navigation")
    val PREREQUISITES           = listOf("tx_understand_terminal")
    const val STAGE             = "termux-basics"
}
