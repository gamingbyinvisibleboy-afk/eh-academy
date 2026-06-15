package com.ethicalhacking.feature.lesson.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusRequester
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.engine.LessonEngineUiState
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.assessment.AssessmentRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.challenge.ChallengeRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.commandinput.CommandInputRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.multiplechoice.MultipleChoiceRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.textquestion.TextQuestionRenderer
import com.ethicalhacking.feature.lesson.ui.blocks.read.*

/**
 * Dispatches a single [LessonBlock] to its dedicated renderer composable.
 *
 * This is the only file that knows about all block types at once.
 * The Kotlin compiler enforces exhaustiveness — a new LessonBlock subclass
 * that is not listed here produces a compile error, not a silent no-op.
 *
 * To add a new block type:
 *   1. Declare it in engine/LessonBlock.kt
 *   2. Create its renderer in ui/blocks/read/ or ui/blocks/interactive/<name>/
 *   3. Add one `is LessonBlock.Xxx -> XxxRenderer(block)` line below
 */
@Composable
internal fun RenderBlock(
    block: LessonBlock,
    uiState: LessonEngineUiState,
    focusRequester: FocusRequester,
    isConnected: Boolean,
    onUpdateInput: (String) -> Unit,
    onSelectChoice: (Int) -> Unit,
    onRunCommand: (String) -> Unit,
) {
    when (block) {
        // ── Read-only ─────────────────────────────────────────────────────────
        is LessonBlock.Mission    -> MissionBlockRenderer(block)
        is LessonBlock.Why        -> WhyBlockRenderer(block)
        is LessonBlock.Concept    -> ConceptBlockRenderer(block)
        is LessonBlock.Theory     -> TheoryBlockRenderer(block)
        is LessonBlock.Usage      -> UsageBlockRenderer(block)
        is LessonBlock.Example    -> ExampleBlockRenderer(block)
        is LessonBlock.RealWorld  -> RealWorldBlockRenderer(block)
        is LessonBlock.Warning    -> WarningBlockRenderer(block)
        is LessonBlock.Tip        -> TipBlockRenderer(block)
        is LessonBlock.Hint       -> HintBlockRenderer(block)
        is LessonBlock.Output     -> OutputBlockRenderer(block)
        is LessonBlock.Solution   -> SolutionBlockRenderer(block)
        is LessonBlock.Summary    -> SummaryBlockRenderer(block)

        // ── Interactive ───────────────────────────────────────────────────────
        is LessonBlock.CommandInput -> CommandInputRenderer(
            block          = block,
            uiState        = uiState,
            focusRequester = focusRequester,
            isConnected    = isConnected,
            onUpdateInput  = onUpdateInput,
            onRun          = onRunCommand,
        )
        is LessonBlock.MultipleChoice -> MultipleChoiceRenderer(
            block          = block,
            uiState        = uiState,
            onSelectChoice = onSelectChoice,
        )
        is LessonBlock.TextQuestion -> TextQuestionRenderer(
            block          = block,
            uiState        = uiState,
            onUpdateInput  = onUpdateInput,
            focusRequester = focusRequester,
        )
        is LessonBlock.Challenge   -> ChallengeRenderer(block)
        is LessonBlock.Assessment  -> AssessmentRenderer(block)
    }
}
