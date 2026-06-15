package com.ethicalhacking.feature.lesson.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.semantics.stableId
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
import com.ethicalhacking.feature.lesson.ui.blocks.read.ConceptBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.ExampleBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.HintBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.MissionBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.OutputBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.RealWorldBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.SolutionBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.SummaryBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.TheoryBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.TipBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.UsageBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.WarningBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.WhyBlockRenderer
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures REAL Compose layout (PNG + bounds) for every lesson block renderer,
 * keyed by its BLOCKTYPE.* registry ID. The portal overlays these on the block
 * type pages so they show the true rendered block, not an HTML mock.
 *
 * Run: ./gradlew :feature:feature-lesson:recordRoborazziDebug --tests "*BlockPortalCaptureTest"
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class BlockPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val bg = Color(0xFF0A0E1A)

    /** Render [content] tagged with [id], then capture its real bounds + PNG. */
    private fun capture(id: String, content: @Composable () -> Unit) {
        rule.setContent {
            EthicalHackingTheme {
                Box(Modifier.width(360.dp).background(bg).padding(16.dp).stableId(id)) { content() }
            }
        }
        LayoutCapture.capture(rule)
    }

    @Test fun mission() = capture("BLOCKTYPE.MISSION") {
        MissionBlockRenderer(LessonBlock.Mission(id = "s", missionNumber = 1,
            objective = "Unmask the owner of a target",
            target = "example.com", tool = "whois", durationMin = 4, xpReward = 15,
            briefing = "Every attack starts with knowing your target. Your job: find out who " +
                "really owns this domain — legally, from public records."))
    }

    @Test fun why() = capture("BLOCKTYPE.WHY") {
        WhyBlockRenderer(LessonBlock.Why(id = "s", heading = "Why This Matters",
            body = "Knowing your working directory is the foundation of all terminal work."))
    }

    @Test fun concept() = capture("BLOCKTYPE.CONCEPT") {
        ConceptBlockRenderer(LessonBlock.Concept(id = "s", title = "The Working Directory",
            body = "Every process has a working directory — the folder it operates from."))
    }

    @Test fun theory() = capture("BLOCKTYPE.THEORY") {
        TheoryBlockRenderer(LessonBlock.Theory(id = "s", title = "Absolute vs Relative Paths",
            body = "An absolute path starts with / from the filesystem root; a relative one does not."))
    }

    @Test fun usage() = capture("BLOCKTYPE.USAGE") {
        UsageBlockRenderer(LessonBlock.Usage(id = "s",
            description = "Print the current working directory", syntax = "pwd [-P]"))
    }

    @Test fun example() = capture("BLOCKTYPE.EXAMPLE") {
        ExampleBlockRenderer(LessonBlock.Example(id = "s", code = "$ pwd",
            label = "Basic usage", output = "/home/kali"))
    }

    @Test fun realWorld() = capture("BLOCKTYPE.REALWORLD") {
        RealWorldBlockRenderer(LessonBlock.RealWorld(id = "s",
            scenario = "You've just SSH'd into an unfamiliar server",
            relevance = "Without pwd you don't know if you're in /home, /tmp, or /var/www."))
    }

    @Test fun warning() = capture("BLOCKTYPE.WARNING") {
        WarningBlockRenderer(LessonBlock.Warning(id = "s",
            text = "Always know your location before running rm -rf."))
    }

    @Test fun tip() = capture("BLOCKTYPE.TIP") {
        TipBlockRenderer(LessonBlock.Tip(id = "s",
            text = "Type pwd first so you know where you are, then navigate."))
    }

    @Test fun hint() = capture("BLOCKTYPE.HINT") {
        HintBlockRenderer(LessonBlock.Hint(id = "s",
            text = "Just type pwd and press Enter. No flags needed."))
    }

    @Test fun output() = capture("BLOCKTYPE.OUTPUT") {
        OutputBlockRenderer(LessonBlock.Output(id = "s", text = "$ pwd\n/home/kali\n$ ",
            label = "Terminal output", format = LessonBlock.OutputFormat.TERMINAL))
    }

    @Test fun solution() = capture("BLOCKTYPE.SOLUTION") {
        SolutionBlockRenderer(LessonBlock.Solution(id = "s", command = "pwd",
            explanation = "pwd prints the absolute path of your current working directory."))
    }

    @Test fun summary() = capture("BLOCKTYPE.SUMMARY") {
        SummaryBlockRenderer(LessonBlock.Summary(id = "s", heading = "Key Takeaways",
            points = listOf("pwd shows your current location", "It returns an absolute path",
                "Use it before relative-path commands")))
    }

    @Test fun commandInput() = capture("BLOCKTYPE.COMMANDINPUT") {
        val id = "s_cmd"
        CommandInputRenderer(
            block = LessonBlock.CommandInput(id = id,
                prompt = "Run pwd to see your current working directory",
                command = "pwd", hint = "Just type pwd and press Enter"),
            uiState = LessonEngineUiState(activeBlockId = id, phase = BlockPhase.Question),
            focusRequester = FocusRequester(), isConnected = false,
            onUpdateInput = {}, onRun = {},
        )
    }

    @Test fun multipleChoice() = capture("BLOCKTYPE.MULTIPLECHOICE") {
        val id = "s_mcq"
        MultipleChoiceRenderer(
            block = LessonBlock.MultipleChoice(id = id,
                question = "Which is a valid absolute path?",
                options = listOf("/home/kali/tools", "tools/scripts", "./config.txt", "~/.bashrc"),
                correctIndex = 0,
                explanation = "/home/kali/tools starts with / — the filesystem root."),
            uiState = LessonEngineUiState(activeBlockId = id),
            onSelectChoice = {},
        )
    }

    @Test fun textQuestion() = capture("BLOCKTYPE.TEXTQUESTION") {
        val id = "s_tq"
        TextQuestionRenderer(
            block = LessonBlock.TextQuestion(id = id, question = "What does pwd stand for?",
                correctAnswer = "print working directory",
                hint = "Think about what the command outputs"),
            uiState = LessonEngineUiState(activeBlockId = id, phase = BlockPhase.Question, inputText = ""),
            onUpdateInput = {}, focusRequester = FocusRequester(),
        )
    }

    @Test fun challenge() = capture("BLOCKTYPE.CHALLENGE") {
        ChallengeRenderer(LessonBlock.Challenge(id = "s",
            description = "Navigate to /tmp and confirm your location using pwd.",
            acceptedCommands = listOf("pwd"), hint = "Use cd /tmp first, then pwd"))
    }

    @Test fun assessment() = capture("BLOCKTYPE.ASSESSMENT") {
        AssessmentRenderer(LessonBlock.Assessment(id = "s", title = "Terminal Navigation Quiz",
            questions = listOf(
                LessonBlock.MultipleChoice(id = "q1", question = "What does pwd output?",
                    options = listOf("Your current directory", "A list of files", "The hostname", "Your username"),
                    correctIndex = 0),
                LessonBlock.TextQuestion(id = "q2", question = "What does pwd stand for?",
                    correctAnswer = "print working directory"),
            ),
            passMark = 0.8f))
    }
}
