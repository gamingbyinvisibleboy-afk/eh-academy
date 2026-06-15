package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ConceptBlock = LessonBlock.Concept(
    id    = "tx09_concept",
    title = "What makes a file hidden",
    body  = "In Linux and Termux, any file or directory whose name starts with a dot (.) is hidden. These are called dotfiles.\n\n  .bashrc         — shell configuration\n  .ssh/           — SSH keys and known hosts\n  .profile        — login shell settings\n\nHidden does not mean secret. It means 'do not show in normal listings' — an organizational convention, not a security feature.",
)
