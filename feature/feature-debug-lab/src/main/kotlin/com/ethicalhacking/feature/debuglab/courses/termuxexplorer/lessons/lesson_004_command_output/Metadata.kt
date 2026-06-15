package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_command_output"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Understanding Command Output"
    const val XP_REWARD         = 5
    const val ESTIMATED_MINUTES = 3
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("output", "terminal", "error-messages", "basics")
    val PREREQUISITES           = listOf("tx_first_command_pwd")
    const val STAGE             = "termux-basics"
}
