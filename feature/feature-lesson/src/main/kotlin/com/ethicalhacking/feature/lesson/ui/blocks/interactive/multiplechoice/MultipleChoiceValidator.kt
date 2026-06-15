package com.ethicalhacking.feature.lesson.ui.blocks.interactive.multiplechoice

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal object MultipleChoiceValidator {
    fun isCorrect(block: LessonBlock.MultipleChoice, selectedIndex: Int): Boolean =
        selectedIndex == block.correctIndex
}
