package com.ethicalhacking.feature.lesson.ui.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.feature.lesson.engine.LessonBlock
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

private val PREVIEW_BG = Color(0xFF0A0E1A)

@Composable
private fun BlockPreviewFrame(content: @Composable () -> Unit) {
    EthicalHackingTheme {
        Box(
            Modifier
                .width(360.dp)
                .background(PREVIEW_BG)
                .padding(16.dp),
        ) { content() }
    }
}

@Preview(name = "Mission Block", showBackground = true)
@Composable
internal fun MissionBlockPreview() = BlockPreviewFrame {
    MissionBlockRenderer(
        LessonBlock.Mission(
            id = "preview_mission",
            missionNumber = 1,
            objective = "Unmask the owner of a target",
            target = "example.com",
            tool = "whois",
            durationMin = 4,
            xpReward = 15,
            briefing = "Every attack starts with knowing your target. Your job: find out who " +
                "really owns this domain — legally, from public records.",
        ),
    )
}

@Preview(name = "Why Block", showBackground = true)
@Composable
internal fun WhyBlockPreview() = BlockPreviewFrame {
    WhyBlockRenderer(
        LessonBlock.Why(
            id = "preview_why",
            heading = "Why This Matters",
            body = "Understanding your current location in the filesystem is the foundation of all " +
                "terminal work. Before running any command, you need to know your working directory.",
        ),
    )
}

@Preview(name = "Concept Block", showBackground = true)
@Composable
internal fun ConceptBlockPreview() = BlockPreviewFrame {
    ConceptBlockRenderer(
        LessonBlock.Concept(
            id = "preview_concept",
            title = "The Working Directory",
            body = "Every process on Linux has a working directory — the folder it operates from. " +
                "pwd (print working directory) shows you this path as an absolute route from /.",
        ),
    )
}

@Preview(name = "Theory Block", showBackground = true)
@Composable
internal fun TheoryBlockPreview() = BlockPreviewFrame {
    TheoryBlockRenderer(
        LessonBlock.Theory(
            id = "preview_theory",
            title = "Absolute vs Relative Paths",
            body = "An absolute path starts with / and describes the full route from the filesystem root. " +
                "A relative path starts from your current working directory and has no leading /.",
        ),
    )
}

@Preview(name = "Usage Block", showBackground = true)
@Composable
internal fun UsageBlockPreview() = BlockPreviewFrame {
    UsageBlockRenderer(
        LessonBlock.Usage(
            id = "preview_usage",
            description = "Print the current working directory to stdout",
            syntax = "pwd [-P]",
        ),
    )
}

@Preview(name = "Example Block", showBackground = true)
@Composable
internal fun ExampleBlockPreview() = BlockPreviewFrame {
    ExampleBlockRenderer(
        LessonBlock.Example(
            id = "preview_example",
            code = "$ pwd",
            label = "Basic usage",
            output = "/home/kali",
        ),
    )
}

@Preview(name = "RealWorld Block", showBackground = true)
@Composable
internal fun RealWorldBlockPreview() = BlockPreviewFrame {
    RealWorldBlockRenderer(
        LessonBlock.RealWorld(
            id = "preview_realworld",
            scenario = "You've just SSH'd into an unfamiliar server",
            relevance = "Without pwd, you don't know if you're in /home/hacker, /tmp, or /var/www. " +
                "This matters for every command that follows — especially destructive ones.",
        ),
    )
}

@Preview(name = "Warning Block", showBackground = true)
@Composable
internal fun WarningBlockPreview() = BlockPreviewFrame {
    WarningBlockRenderer(
        LessonBlock.Warning(
            id = "preview_warning",
            text = "Changing directories without tracking where you came from can leave you " +
                "lost in an unfamiliar filesystem. Always know your location before rm -rf.",
        ),
    )
}

@Preview(name = "Tip Block", showBackground = true)
@Composable
internal fun TipBlockPreview() = BlockPreviewFrame {
    TipBlockRenderer(
        LessonBlock.Tip(
            id = "preview_tip",
            text = "Combine pwd with cd — type pwd first so you know where you are, " +
                "then navigate. This habit eliminates one of the most common beginner mistakes.",
        ),
    )
}

@Preview(name = "Hint Block", showBackground = true)
@Composable
internal fun HintBlockPreview() = BlockPreviewFrame {
    HintBlockRenderer(
        LessonBlock.Hint(
            id = "preview_hint",
            text = "Just type pwd and press Enter. No flags or arguments needed for a basic directory check.",
        ),
    )
}

@Preview(name = "Output Block — Terminal", showBackground = true)
@Composable
internal fun OutputBlockTerminalPreview() = BlockPreviewFrame {
    OutputBlockRenderer(
        LessonBlock.Output(
            id = "preview_output_terminal",
            text = "$ pwd\n/home/kali\n$ ",
            label = "Terminal output",
            format = LessonBlock.OutputFormat.TERMINAL,
        ),
    )
}

@Preview(name = "Output Block — Tree", showBackground = true)
@Composable
internal fun OutputBlockTreePreview() = BlockPreviewFrame {
    OutputBlockRenderer(
        LessonBlock.Output(
            id = "preview_output_tree",
            text = "/home/kali\n├── Desktop\n├── Documents\n├── Downloads\n└── tools\n    ├── nmap\n    └── burpsuite",
            label = "Directory tree",
            format = LessonBlock.OutputFormat.TREE,
        ),
    )
}

@Preview(name = "Solution Block", showBackground = true)
@Composable
internal fun SolutionBlockPreview() = BlockPreviewFrame {
    SolutionBlockRenderer(
        LessonBlock.Solution(
            id = "preview_solution",
            command = "pwd",
            explanation = "pwd prints the absolute path of your current working directory to stdout. " +
                "The -P flag resolves any symlinks in the path.",
        ),
    )
}

@Preview(name = "Summary Block", showBackground = true)
@Composable
internal fun SummaryBlockPreview() = BlockPreviewFrame {
    SummaryBlockRenderer(
        LessonBlock.Summary(
            id = "preview_summary",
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
