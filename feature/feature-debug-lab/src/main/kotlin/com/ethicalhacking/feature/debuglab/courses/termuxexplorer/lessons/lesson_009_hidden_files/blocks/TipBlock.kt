package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_009_hidden_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val TipBlock = LessonBlock.Tip(
    id   = "tx09_tip",
    text = "During security assessments, ls -la is the standard because it reveals hidden config files and their permissions at once. A .ssh directory with world-readable keys, for example, is an immediate finding.",
)
