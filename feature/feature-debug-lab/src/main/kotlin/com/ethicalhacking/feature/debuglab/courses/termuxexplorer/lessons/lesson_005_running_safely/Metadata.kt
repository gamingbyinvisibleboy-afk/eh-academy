package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_005_running_safely

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_running_safely"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Running Commands Safely"
    const val XP_REWARD         = 5
    const val ESTIMATED_MINUTES = 3
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("safety", "terminal", "security", "awareness")
    val PREREQUISITES           = listOf("tx_command_output")
    const val STAGE             = "termux-basics"
}
