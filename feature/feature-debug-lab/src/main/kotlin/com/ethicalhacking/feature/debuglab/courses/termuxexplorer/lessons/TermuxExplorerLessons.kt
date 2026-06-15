package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons

import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_001_what_is_termux.LESSON_WHAT_IS_TERMUX
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_002_terminal_basics.LESSON_TERMINAL_BASICS
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_003_first_command.LESSON_FIRST_COMMAND
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_004_command_output.LESSON_COMMAND_OUTPUT
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_005_running_safely.LESSON_RUNNING_SAFELY
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_006_getting_help.LESSON_GETTING_HELP
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory.LESSON_WORKING_DIRECTORY
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_008_listing_files.LESSON_LISTING_FILES
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files.LESSON_HIDDEN_FILES
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd.LESSON_NAVIGATE_CD
import com.ethicalhacking.feature.lesson.engine.Lesson

/**
 * Ordered lesson list for the Termux Explorer course.
 *
 * Add new lessons here in the order students should encounter them.
 * Each lesson is defined in its own lesson_XXX_name/ folder.
 * This file is the only file that changes when a new lesson is added to the course.
 */
val TERMUX_EXPLORER_LESSONS: List<Lesson> = listOf(
    LESSON_WHAT_IS_TERMUX,
    LESSON_TERMINAL_BASICS,
    LESSON_FIRST_COMMAND,
    LESSON_COMMAND_OUTPUT,
    LESSON_RUNNING_SAFELY,
    LESSON_GETTING_HELP,
    LESSON_WORKING_DIRECTORY,
    LESSON_LISTING_FILES,
    LESSON_HIDDEN_FILES,
    LESSON_NAVIGATE_CD,
)
