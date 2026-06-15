package com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.lesson_010_navigate_cd

import com.ethicalhacking.feature.lesson.engine.FlowAction
import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal val ChallengeBlock = LessonBlock.Challenge(
    id               = "tx10_challenge",
    description      = "You are in /tmp. Navigate back to your home directory using any method you know.",
    acceptedCommands = listOf("cd", "cd ~", "cd ~/", "cd /data/data/com.termux/files/home"),
    hint             = "Both 'cd' alone and 'cd ~' return you to your home directory.",
    isRequired       = true,
    onSuccess        = FlowAction.NextBlock,
    onFailure        = FlowAction.ShowHint,
)
