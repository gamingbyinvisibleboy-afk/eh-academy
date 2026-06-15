package com.ethicalhacking.feature.lesson.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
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
import com.ethicalhacking.feature.lesson.ui.blocks.read.ConceptBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.ExampleBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.HintBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.OutputBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.RealWorldBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.SolutionBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.SummaryBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.TheoryBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.TipBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.UsageBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.WarningBlockRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.WhyBlockRenderer
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h800dp-xxhdpi")
class BlockScreenshotTests {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val bg = Color(0xFF0A0E1A)

    private fun frame(block: @androidx.compose.runtime.Composable () -> Unit) {
        composeTestRule.setContent {
            EthicalHackingTheme {
                Box(
                    Modifier
                        .width(360.dp)
                        .background(bg)
                        .padding(16.dp),
                ) { block() }
            }
        }
    }

    // ── Read-only blocks ──────────────────────────────────────────────────────

    @Test
    fun whyBlock() {
        frame {
            WhyBlockRenderer(
                LessonBlock.Why(
                    id = "s_why",
                    heading = "Why This Matters",
                    body = "Understanding your current location in the filesystem is the foundation " +
                        "of all terminal work. Before running any command, you need to know your " +
                        "working directory.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/why_block.png")
    }

    @Test
    fun conceptBlock() {
        frame {
            ConceptBlockRenderer(
                LessonBlock.Concept(
                    id = "s_concept",
                    title = "The Working Directory",
                    body = "Every process on Linux has a working directory — the folder it operates " +
                        "from. pwd (print working directory) shows you this path as an absolute " +
                        "route from /.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/concept_block.png")
    }

    @Test
    fun theoryBlock() {
        frame {
            TheoryBlockRenderer(
                LessonBlock.Theory(
                    id = "s_theory",
                    title = "Absolute vs Relative Paths",
                    body = "An absolute path starts with / and describes the full route from the " +
                        "filesystem root. A relative path starts from your current working " +
                        "directory and has no leading /.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/theory_block.png")
    }

    @Test
    fun usageBlock() {
        frame {
            UsageBlockRenderer(
                LessonBlock.Usage(
                    id = "s_usage",
                    description = "Print the current working directory to stdout",
                    syntax = "pwd [-P]",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/usage_block.png")
    }

    @Test
    fun exampleBlock() {
        frame {
            ExampleBlockRenderer(
                LessonBlock.Example(
                    id = "s_example",
                    code = "$ pwd",
                    label = "Basic usage",
                    output = "/home/kali",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/example_block.png")
    }

    @Test
    fun realWorldBlock() {
        frame {
            RealWorldBlockRenderer(
                LessonBlock.RealWorld(
                    id = "s_realworld",
                    scenario = "You've just SSH'd into an unfamiliar server",
                    relevance = "Without pwd, you don't know if you're in /home/hacker, /tmp, or " +
                        "/var/www. This matters for every command that follows — especially " +
                        "destructive ones like rm -rf.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/realworld_block.png")
    }

    @Test
    fun warningBlock() {
        frame {
            WarningBlockRenderer(
                LessonBlock.Warning(
                    id = "s_warning",
                    text = "Changing directories without tracking where you came from can leave you " +
                        "lost in an unfamiliar filesystem. Always know your location before rm -rf.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/warning_block.png")
    }

    @Test
    fun tipBlock() {
        frame {
            TipBlockRenderer(
                LessonBlock.Tip(
                    id = "s_tip",
                    text = "Combine pwd with cd — type pwd first so you know where you are, then " +
                        "navigate. This habit eliminates one of the most common beginner mistakes.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/tip_block.png")
    }

    @Test
    fun hintBlock() {
        frame {
            HintBlockRenderer(
                LessonBlock.Hint(
                    id = "s_hint",
                    text = "Just type pwd and press Enter. No flags or arguments needed for a basic " +
                        "directory check.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/hint_block.png")
    }

    @Test
    fun outputBlock() {
        frame {
            OutputBlockRenderer(
                LessonBlock.Output(
                    id = "s_output",
                    text = "$ pwd\n/home/kali\n$ ",
                    label = "Terminal output",
                    format = LessonBlock.OutputFormat.TERMINAL,
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/output_block.png")
    }

    @Test
    fun solutionBlock() {
        frame {
            SolutionBlockRenderer(
                LessonBlock.Solution(
                    id = "s_solution",
                    command = "pwd",
                    explanation = "pwd prints the absolute path of your current working directory to " +
                        "stdout. The -P flag resolves any symlinks in the path.",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/solution_block.png")
    }

    @Test
    fun summaryBlock() {
        frame {
            SummaryBlockRenderer(
                LessonBlock.Summary(
                    id = "s_summary",
                    heading = "Key Takeaways",
                    points = listOf(
                        "pwd shows your current location in the filesystem",
                        "It returns an absolute path starting with /",
                        "Use it before running commands that depend on relative paths",
                        "The -P flag resolves symlinks to their physical location",
                    ),
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/summary_block.png")
    }

    // ── Interactive blocks ────────────────────────────────────────────────────

    @Test
    fun commandInputBlock() {
        val blockId = "s_cmd"
        frame {
            CommandInputRenderer(
                block = LessonBlock.CommandInput(
                    id = blockId,
                    prompt = "Run the pwd command to see your current working directory",
                    command = "pwd",
                    hint = "Just type pwd and press Enter",
                ),
                uiState = LessonEngineUiState(
                    activeBlockId = blockId,
                    phase = BlockPhase.Question,
                ),
                focusRequester = FocusRequester(),
                isConnected = false,
                onUpdateInput = {},
                onRun = {},
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/commandinput_block.png")
    }

    @Test
    fun multipleChoiceBlock() {
        val blockId = "s_mcq"
        frame {
            MultipleChoiceRenderer(
                block = LessonBlock.MultipleChoice(
                    id = blockId,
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
                uiState = LessonEngineUiState(activeBlockId = blockId),
                onSelectChoice = {},
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/multiplechoice_block.png")
    }

    @Test
    fun textQuestionBlock() {
        val blockId = "s_tq"
        frame {
            TextQuestionRenderer(
                block = LessonBlock.TextQuestion(
                    id = blockId,
                    question = "What does pwd stand for?",
                    correctAnswer = "print working directory",
                    hint = "Think about what the command outputs to the terminal",
                ),
                uiState = LessonEngineUiState(
                    activeBlockId = blockId,
                    phase = BlockPhase.Question,
                    inputText = "",
                ),
                onUpdateInput = {},
                focusRequester = FocusRequester(),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/textquestion_block.png")
    }

    @Test
    fun challengeBlock() {
        frame {
            ChallengeRenderer(
                LessonBlock.Challenge(
                    id = "s_challenge",
                    description = "Navigate to /tmp and confirm your location using pwd. " +
                        "You'll need two commands: cd to move, then pwd to verify.",
                    acceptedCommands = listOf("pwd"),
                    hint = "Use cd /tmp first, then pwd to verify",
                ),
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/challenge_block.png")
    }

    @Test
    fun assessmentBlock() {
        frame {
            AssessmentRenderer(
                LessonBlock.Assessment(
                    id = "s_assessment",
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
        composeTestRule.onRoot().captureRoboImage("blocks/assessment_block.png")
    }

    // ── BlockInteraction result state (shows a completed answer) ─────────────

    @Test
    fun multipleChoiceBlockAnswered() {
        val blockId = "s_mcq_done"
        val block = LessonBlock.MultipleChoice(
            id = blockId,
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
        frame {
            MultipleChoiceRenderer(
                block = block,
                uiState = LessonEngineUiState(
                    activeBlockId = blockId,
                    selectedChoice = 0,
                    blockResults = mapOf(
                        blockId to BlockInteraction(
                            blockId = blockId,
                            input = "/home/kali/tools",
                            output = "",
                            isCorrect = true,
                        ),
                    ),
                ),
                onSelectChoice = {},
            )
        }
        composeTestRule.onRoot().captureRoboImage("blocks/multiplechoice_block_answered.png")
    }
}
