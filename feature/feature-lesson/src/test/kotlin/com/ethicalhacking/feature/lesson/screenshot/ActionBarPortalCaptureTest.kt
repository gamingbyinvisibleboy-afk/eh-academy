package com.ethicalhacking.feature.lesson.screenshot

import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.feature.lesson.engine.BlockPhase
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.engine.LessonEngineUiState
import com.ethicalhacking.feature.lesson.ui.ActionArea
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Captures LESSON.ACTION_BAR + its phase-dependent buttons (RUN / CHECK / CONTINUE). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class ActionBarPortalCaptureTest {

    @get:Rule val rule = createComposeRule()

    private fun render(uiState: LessonEngineUiState, isConnected: Boolean) {
        rule.setContent { EthicalHackingTheme {
            ActionArea(uiState = uiState, isConnected = isConnected,
                onRun = {}, onCheck = {}, onContinue = {}, onStart = {}, onRetry = {}, onNext = {})
        } }
        LayoutCapture.capture(rule)
    }

    @Test fun runButton() {
        val block = LessonBlock.CommandInput(id = "b", prompt = "Run pwd", command = "pwd", hint = "")
        render(LessonEngineUiState(visibleBlocks = listOf(block), activeBlockId = "b",
            phase = BlockPhase.Question, inputText = "pwd"), isConnected = true)
    }

    @Test fun checkButton() {
        val block = LessonBlock.TextQuestion(id = "b", question = "What does pwd stand for?",
            correctAnswer = "print working directory", hint = "")
        render(LessonEngineUiState(visibleBlocks = listOf(block), activeBlockId = "b",
            phase = BlockPhase.Question, inputText = "print working directory"), isConnected = false)
    }

    @Test fun continueButton() {
        val block = LessonBlock.TextQuestion(id = "b", question = "q", correctAnswer = "a", hint = "")
        render(LessonEngineUiState(visibleBlocks = listOf(block), activeBlockId = "b",
            phase = BlockPhase.Correct(input = "a")), isConnected = false)
    }
}
