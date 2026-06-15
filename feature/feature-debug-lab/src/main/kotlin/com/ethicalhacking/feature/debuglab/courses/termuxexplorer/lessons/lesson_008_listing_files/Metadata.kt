package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_008_listing_files

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_listing_files_ls"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "Listing Files"
    const val XP_REWARD         = 20
    const val ESTIMATED_MINUTES = 5
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("ls", "files", "filesystem", "navigation")
    val PREREQUISITES           = listOf("tx_working_directory")
    const val STAGE             = "filesystem"
}
