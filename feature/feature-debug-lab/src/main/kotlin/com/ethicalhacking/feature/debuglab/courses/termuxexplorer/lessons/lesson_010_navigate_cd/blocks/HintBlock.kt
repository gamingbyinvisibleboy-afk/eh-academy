package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val HintBlock = LessonBlock.Hint(
    id   = "tx10_hint",
    text = "cd produces no output when it succeeds — that is normal. After running cd /tmp, you will see the prompt return immediately with no message. Run pwd to confirm you are now in /tmp.",
)
