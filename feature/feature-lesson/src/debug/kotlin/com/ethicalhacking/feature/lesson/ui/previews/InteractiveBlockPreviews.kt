package com.ethicalhacking.feature.lesson.ui.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.feature.lesson.engine.BlockInteraction
import com.ethicalhacking.feature.lesson.engine.BlockPhase
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.engine.LessonEngineUiState
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.assessment.AssessmentRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.challenge.ChallengeRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.commandinput.CommandInputRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.multiplechoice.MultipleChoiceRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.textquestion.TextQuestionRenderer

private val PREVIEW_BG = Color(0xFF0A0E1A)
private val PREVIEW_CMD_ID = "preview_cmd"
private val PREVIEW_MCQ_ID = "preview_mcq"
private val PREVIEW_TQ_ID  = "preview_tq"

@Composable
private fun InteractivePreviewFrame(content: @Composable () -> Unit) {
    EthicalHackingTheme {
        Box(
            Modifier
                .width(360.dp)
                .background(PREVIEW_BG)
                .padding(16.dp),
        ) { content() }
    }
}

@Preview(name = "CommandInput — Active (not connected)", showBackground = true)
@Composable
internal fun CommandInputPreviewDisconnected() = InteractivePreviewFrame {
    CommandInputRenderer(
        block = LessonBlock.CommandInput(
            id = PREVIEW_CMD_ID,
            prompt = "Run the pwd command to see your current working directory",
            command = "pwd",
            hint = "Just type pwd and press Enter",
        ),
        uiState = LessonEngineUiState(
            activeBlockId = PREVIEW_CMD_ID,
            phase = BlockPhase.Question,
        ),
        focusRequester = FocusRequester(),
        isConnected = false,
        onUpdateInput = {},
        onRun = {},
    )
}

@Preview(name = "CommandInput — Active (connected)", showBackground = true)
@Composable
internal fun CommandInputPreviewConnected() = InteractivePreviewFrame {
    CommandInputRenderer(
        block = LessonBlock.CommandInput(
            id = PREVIEW_CMD_ID,
            prompt = "Run the pwd command to see your current working directory",
            command = "pwd",
            hint = "Just type pwd and press Enter",
        ),
        uiState = LessonEngineUiState(
            activeBlockId = PREVIEW_CMD_ID,
            phase = BlockPhase.Question,
            inputText = "pwd",
        ),
        focusRequester = FocusRequester(),
        isConnected = true,
        onUpdateInput = {},
        onRun = {},
    )
}

@Preview(name = "MultipleChoice — Unanswered", showBackground = true)
@Composable
internal fun MultipleChoicePreviewUnanswered() = InteractivePreviewFrame {
    MultipleChoiceRenderer(
        block = LessonBlock.MultipleChoice(
            id = PREVIEW_MCQ_ID,
            question = "Which of these is a valid absolute path?",
            options = listOf(
                "/home/kali/tools",
                "tools/scripts",
                "./config.txt",
                "~/.bashrc",
            ),
            correctIndex = 0,
            explanation = "/home/kali/tools starts with / — that is the filesystem root.",
        ),
        uiState = LessonEngineUiState(activeBlockId = PREVIEW_MCQ_ID),
        onSelectChoice = {},
    )
}

@Preview(name = "MultipleChoice — Answered correctly", showBackground = true)
@Composable
internal fun MultipleChoicePreviewAnswered() = InteractivePreviewFrame {
    val block = LessonBlock.MultipleChoice(
        id = PREVIEW_MCQ_ID,
        question = "Which of these is a valid absolute path?",
        options = listOf(
            "/home/kali/tools",
            "tools/scripts",
            "./config.txt",
            "~/.bashrc",
        ),
        correctIndex = 0,
        explanation = "/home/kali/tools starts with / — that is the filesystem root.",
    )
    MultipleChoiceRenderer(
        block = block,
        uiState = LessonEngineUiState(
            activeBlockId = PREVIEW_MCQ_ID,
            selectedChoice = 0,
            blockResults = mapOf(
                PREVIEW_MCQ_ID to BlockInteraction(
                    blockId = PREVIEW_MCQ_ID,
                    input = "/home/kali/tools",
                    output = "",
                    isCorrect = true,
                ),
            ),
        ),
        onSelectChoice = {},
    )
}

@Preview(name = "TextQuestion — Active", showBackground = true)
@Composable
internal fun TextQuestionPreview() = InteractivePreviewFrame {
    TextQuestionRenderer(
        block = LessonBlock.TextQuestion(
            id = PREVIEW_TQ_ID,
            question = "What does pwd stand for?",
            correctAnswer = "print working directory",
            hint = "Think about what the command outputs to the terminal",
        ),
        uiState = LessonEngineUiState(
            activeBlockId = PREVIEW_TQ_ID,
            phase = BlockPhase.Question,
            inputText = "",
        ),
        onUpdateInput = {},
        focusRequester = FocusRequester(),
    )
}

@Preview(name = "Challenge Block", showBackground = true)
@Composable
internal fun ChallengePreview() = InteractivePreviewFrame {
    ChallengeRenderer(
        LessonBlock.Challenge(
            id = "preview_challenge",
            description = "Navigate to /tmp and confirm your location using pwd. " +
                "You'll need two commands: cd to move, then pwd to verify.",
            acceptedCommands = listOf("pwd"),
            hint = "Use cd /tmp first, then pwd to verify",
        ),
    )
}

@Preview(name = "Assessment Block", showBackground = true)
@Composable
internal fun AssessmentPreview() = InteractivePreviewFrame {
    AssessmentRenderer(
        LessonBlock.Assessment(
            id = "preview_assessment",
            title = "Terminal Navigation Quiz",
            questions = listOf(
                LessonBlock.MultipleChoice(
                    id = "q1",
                    question = "What does pwd output?",
                    options = listOf("Your current directory", "A list of files", "The hostname", "Your username"),
                    correctIndex = 0,
                ),
                LessonBlock.TextQuestion(
                    id = "q2",
                    question = "What does pwd stand for?",
                    correctAnswer = "print working directory",
                ),
            ),
            passMark = 0.8f,
        ),
    )
}
