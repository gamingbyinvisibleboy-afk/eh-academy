package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_007_working_directory

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val WhyBlock = LessonBlock.Why(
    id      = "tx07_why",
    heading = "Why does your working directory matter?",
    body    = "Every command you run happens somewhere. When you create a file, it appears in your working directory. When you reference a file by name alone, the shell looks in your working directory first. Getting your location wrong causes commands to fail or affect the wrong files. Knowing exactly where you are prevents every category of that mistake.",
)
