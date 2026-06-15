package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_008_listing_files

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ExampleBasicBlock = LessonBlock.Example(
    id     = "tx08_example_basic",
    label  = "Basic ls",
    code   = "ls",
    output = "downloads  notes  scripts",
)

internal val ExampleDetailedBlock = LessonBlock.Example(
    id     = "tx08_example_detailed",
    label  = "ls -la — full details including hidden files",
    code   = "ls -la",
    output = "total 32\ndrwx------ 4 u0_a123 u0_a123 4096 Jun 10 09:15 .\ndrwxr-xr-x 7 u0_a123 u0_a123 4096 Jun 10 09:00 ..\n-rw-r--r-- 1 u0_a123 u0_a123  220 Jun 10 09:00 .bashrc\ndrwxr-xr-x 2 u0_a123 u0_a123 4096 Jun 10 09:10 downloads\ndrwxr-xr-x 2 u0_a123 u0_a123 4096 Jun 10 09:12 scripts",
)
