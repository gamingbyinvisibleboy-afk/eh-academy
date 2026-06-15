package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_006_getting_help

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_getting_help"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Getting Help with Commands"
    const val XP_REWARD         = 15
    const val ESTIMATED_MINUTES = 4
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("help", "documentation", "flags", "terminal")
    val PREREQUISITES           = listOf("tx_running_safely")
    const val STAGE             = "termux-basics"
}
