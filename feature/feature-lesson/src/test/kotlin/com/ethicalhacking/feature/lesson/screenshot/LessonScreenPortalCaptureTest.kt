package com.ethicalhacking.feature.lesson.screenshot

import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.feature.lesson.engine.BlockPhase
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.engine.LessonEngineUiState
import com.ethicalhacking.feature.lesson.ui.LessonEngineContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Captures SCREEN.LESSON — the assembled lesson screen with real blocks. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class LessonScreenPortalCaptureTest {
    @get:Rule val rule = createComposeRule()

    @Test fun capture() {
        val blocks = listOf(
            LessonBlock.Concept(id = "c", title = "The Working Directory",
                body = "Every process has a working directory it operates from."),
            LessonBlock.CommandInput(id = "cmd", prompt = "Run pwd", command = "pwd", hint = ""),
        )
        rule.setContent { EthicalHackingTheme {
            LessonEngineContent(
                title = "pwd — Print Working Directory",
                isConnected = true, connUser = "kali",
                uiState = LessonEngineUiState(visibleBlocks = blocks, activeBlockId = "cmd",
                    phase = BlockPhase.Question, inputText = "pwd"),
                focusRequester = remember { FocusRequester() },
                scrollState = rememberScrollState(),
                onBack = {}, onUpdateInput = {}, onSelectChoice = {}, onRunCommand = {},
                onRun = {}, onCheck = {}, onContinue = {}, onStart = {}, onRetry = {}, onNext = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
