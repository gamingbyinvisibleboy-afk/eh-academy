package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val SummaryBlock = LessonBlock.Summary(
    id      = "tx09_summary",
    heading = "Key Takeaways",
    points  = listOf(
        "Files starting with . (dot) are hidden from normal ls output",
        "Hidden means 'not shown by default' — not secret or protected",
        "ls -a or ls -la reveals all dotfiles",
        ". is the current directory, .. is the parent — both always exist",
        "Critical config files (.bashrc, .ssh/, .profile) are dotfiles",
    ),
)
