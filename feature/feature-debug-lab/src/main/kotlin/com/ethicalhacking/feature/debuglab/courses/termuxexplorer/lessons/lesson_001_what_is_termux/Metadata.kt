package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_001_what_is_termux

import com.ethicalhacking.feature.lesson.engine.Difficulty

internal object Metadata {
    const val ID                = "tx_what_is_termux"
    const val COURSE_ID         = "termux-explorer"
    const val TITLE             = "What is Termux?"
    const val XP_REWARD         = 5
    const val ESTIMATED_MINUTES = 3
    val DIFFICULTY              = Difficulty.BEGINNER
    val TAGS                    = listOf("termux", "intro", "android", "terminal")
    val PREREQUISITES: List<String> = emptyList()
    const val STAGE             = "termux-basics"
}
