package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_navigate_cd"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Navigating Directories"
    const val XP_REWARD         = 25
    const val ESTIMATED_MINUTES = 5
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("cd", "navigation", "filesystem", "paths")
    val PREREQUISITES           = listOf("tx_hidden_files")
    const val STAGE             = "filesystem"
}
