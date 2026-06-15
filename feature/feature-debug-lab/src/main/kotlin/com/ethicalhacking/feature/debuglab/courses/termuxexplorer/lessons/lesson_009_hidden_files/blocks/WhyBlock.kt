package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val WhyBlock = LessonBlock.Why(
    id      = "tx09_why",
    heading = "Why do hidden files matter?",
    body    = "The most important configuration files on a Linux system are hidden. Shell settings, SSH keys, environment variables, and application configurations are all stored in dotfiles. A directory that looks empty with ls often contains dozens of files with ls -a. Missing them means missing how the system actually works.",
)
