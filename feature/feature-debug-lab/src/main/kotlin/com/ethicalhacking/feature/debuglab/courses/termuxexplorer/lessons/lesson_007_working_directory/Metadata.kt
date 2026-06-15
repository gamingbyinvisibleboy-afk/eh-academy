package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_working_directory"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Current Working Directory"
    const val XP_REWARD         = 15
    const val ESTIMATED_MINUTES = 4
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("pwd", "filesystem", "paths", "navigation")
    val PREREQUISITES           = listOf("tx_getting_help")
    const val STAGE             = "filesystem"
}
