package com.ethicalhacking.feature.lesson.ui.blocks.interactive.textquestion

import com.ethicalhacking.feature.lesson.engine.LessonBlock

internal object TextQuestionValidator {
    fun isCorrect(block: LessonBlock.TextQuestion, answer: String): Boolean {
        val input = answer.trim()
        return if (block.caseSensitive) input == block.correctAnswer
               else input.lowercase() == block.correctAnswer.lowercase()
    }
}
