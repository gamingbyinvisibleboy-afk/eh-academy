package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_hidden_files"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Understanding Hidden Files"
    const val XP_REWARD         = 20
    const val ESTIMATED_MINUTES = 4
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("hidden-files", "ls", "dotfiles", "filesystem")
    val PREREQUISITES           = listOf("tx_listing_files_ls")
    const val STAGE             = "filesystem"
}
