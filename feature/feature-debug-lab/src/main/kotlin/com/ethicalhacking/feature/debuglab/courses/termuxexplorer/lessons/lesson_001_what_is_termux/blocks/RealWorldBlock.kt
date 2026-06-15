package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_001_what_is_termux

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val RealWorldBlock = LessonBlock.RealWorld(
    id        = "tx01_realworld",
    scenario  = "A security researcher is at a conference and needs to scan the local network. She opens Termux on her phone, runs nmap, and discovers the conference Wi-Fi has 47 devices connected — including printers and smart TVs with no authentication.",
    relevance = "This is not unusual. Professional security work happens wherever you have a terminal. Termux is that terminal, in your pocket, running on hardware you already own.",
)
