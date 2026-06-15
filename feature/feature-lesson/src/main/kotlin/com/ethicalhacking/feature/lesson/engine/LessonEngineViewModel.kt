package com.ethicalhacking.feature.lesson.engine

import android.content.Context
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.common.repository.ProgressRepository
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.commandinput.CommandInputValidator
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.multiplechoice.MultipleChoiceValidator
import com.ethicalhacking.feature.lesson.ui.blocks.interactive.textquestion.TextQuestionValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "LessonEngine"

// ── UI State ──────────────────────────────────────────────────────────────────

sealed class BlockPhase {
    /** A Mission briefing is showing alone; the "START MISSION" button begins the lesson. */
    data object Intro     : BlockPhase()
    data object Reading   : BlockPhase()   // a read-only page; advances via "Continue"
    data object Question  : BlockPhase()
    data object Running   : BlockPhase()
    data class  Correct(val input: String, val output: String = "")   : BlockPhase()
    data class  Incorrect(val input: String, val output: String = "") : BlockPhase()
    data object Complete  : BlockPhase()
}

data class LessonEngineUiState(
    val visibleBlocks:  List<LessonBlock>              = emptyList(),
    val activeBlockId:  String?                        = null,
    val phase:          BlockPhase                     = BlockPhase.Question,
    val inputText:      String                         = "",
    val selectedChoice: Int?                           = null,
    val blockResults:   Map<String, BlockInteraction>  = emptyMap(),
    val isComplete:     Boolean                        = false,
) {
    val activeBlock: LessonBlock?
        get() = visibleBlocks.firstOrNull { it.id == activeBlockId }
}

// ── ViewModel ─────────────────────────────────────────────────────────────────

@HiltViewModel
class LessonEngineViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    private val gamificationRepo: com.ethicalhacking.core.gamification.repository.GamificationRepository,
) : ViewModel() {

    val courseId: String = checkNotNull(savedStateHandle["courseId"])
    val lessonId: String = checkNotNull(savedStateHandle["lessonId"])

    private val progressRepo = ProgressRepository(context)

    private val _uiState = MutableStateFlow(LessonEngineUiState())
    val uiState: StateFlow<LessonEngineUiState> = _uiState.asStateFlow()

    private var lesson: Lesson? = null

    // ── Initialisation ────────────────────────────────────────────────────────

    /** Index of the single block currently shown (one block per page). */
    private var currentIndex = 0

    fun loadLesson(l: Lesson) {
        if (lesson != null) return
        lesson = l
        goToBlock(0)
        viewModelScope.launch {
            val completed = progressRepo.completedLessons(courseId).first()
            if (l.id in completed) {
                _uiState.update { it.copy(isComplete = true, phase = BlockPhase.Complete) }
            }
        }
    }

    /**
     * Show ONLY the block at [idx] (Duolingo-style one-page-per-step). Picks the
     * phase from the block: Mission → Intro (START MISSION), interactive → Question,
     * any other read-only block → Reading (Continue). Past the end → Complete.
     */
    private fun goToBlock(idx: Int) {
        val l = lesson ?: return
        if (idx >= l.blocks.size) {
            _uiState.update { it.copy(isComplete = true, phase = BlockPhase.Complete) }
            persistCompletion(l)
            return
        }
        currentIndex = idx
        val block = l.blocks[idx]
        _uiState.update {
            it.copy(
                visibleBlocks  = listOf(block),
                activeBlockId  = if (block.isInteractive()) block.id else null,
                phase = when {
                    block is LessonBlock.Mission -> BlockPhase.Intro
                    block.isInteractive()        -> BlockPhase.Question
                    else                         -> BlockPhase.Reading
                },
                inputText      = "",
                selectedChoice = null,
            )
        }
    }

    // ── Student input ─────────────────────────────────────────────────────────

    fun updateInput(text: String) { _uiState.update { it.copy(inputText = text) } }

    fun selectChoice(index: Int) { _uiState.update { it.copy(selectedChoice = index) } }

    /**
     * Called by the Screen when an SSH command has finished executing.
     * The ViewModel owns correctness evaluation — the Screen passes raw strings only.
     * Handles both CommandInput (exact/prefix match) and Challenge (any accepted command).
     */
    fun onCommandExecuted(command: String, output: String) {
        val trimmed = command.trim()
        val safeOut = output.ifBlank { "(no output)" }
        Log.d(TAG, "onCommandExecuted: cmd='$trimmed' output='${safeOut.take(120)}'")
        when (val block = _uiState.value.activeBlock) {
            is LessonBlock.CommandInput -> {
                val isCorrect = CommandInputValidator.isCorrect(block, trimmed, safeOut)
                Log.d(TAG, "CommandInput validation: isCorrect=$isCorrect blockId=${block.id}")
                applyInteraction(block.id, BlockInteraction(block.id, trimmed, safeOut, isCorrect))
            }
            is LessonBlock.Challenge -> {
                val isCorrect = block.acceptedCommands.any {
                    CommandInputValidator.commandMatchesSpec(trimmed, it)
                }
                Log.d(TAG, "Challenge validation: isCorrect=$isCorrect blockId=${block.id}")
                applyInteraction(block.id, BlockInteraction(block.id, trimmed, safeOut, isCorrect))
            }
            else -> {}
        }
    }

    /**
     * Called by the Screen when command execution itself failed (SSH not connected,
     * execution timed out, network error). Transitions out of Running without
     * evaluating command correctness — the student did not get a wrong answer.
     */
    fun setExecutionError(message: String) {
        Log.w(TAG, "setExecutionError: $message")
        _uiState.update { it.copy(phase = BlockPhase.Incorrect(input = "", output = message)) }
    }

    /**
     * Called by the Screen when the student submits a non-SSH answer.
     * The ViewModel evaluates correctness based on the active block's own data.
     * The Screen never receives or computes an isCorrect value.
     */
    fun submitAnswer() {
        val state = _uiState.value
        when (val block = state.activeBlock) {
            is LessonBlock.MultipleChoice -> {
                val choice = state.selectedChoice ?: return
                val isCorrect = MultipleChoiceValidator.isCorrect(block, choice)
                val answer    = block.options.getOrElse(choice) { "" }
                applyInteraction(block.id, BlockInteraction(block.id, answer, "", isCorrect))
            }
            is LessonBlock.TextQuestion -> {
                val input = state.inputText.trim()
                if (input.isBlank()) return
                val isCorrect = TextQuestionValidator.isCorrect(block, input)
                applyInteraction(block.id, BlockInteraction(block.id, input, "", isCorrect))
            }
            // No-SSH PRACTICE: when not connected to SSH, a CommandInput is graded by
            // matching the typed command against the expected (no execution, no output).
            // Safe commands (nslookup, dig, ls…) are playable offline; with SSH the
            // screen routes to onCommandExecuted instead for real execution.
            is LessonBlock.CommandInput -> {
                val input = state.inputText.trim()
                if (input.isBlank()) return
                val isCorrect = CommandInputValidator.commandMatchesSpec(input, block.command) ||
                    block.alternateCommands.any { CommandInputValidator.commandMatchesSpec(input, it) }
                applyInteraction(block.id, BlockInteraction(block.id, input, "", isCorrect))
            }
            else -> {}
        }
    }

    /** Called by the Screen the moment termVm.runCommand() is dispatched. */
    fun setRunning() {
        Log.d(TAG, "setRunning: activeBlock=${_uiState.value.activeBlockId}")
        _uiState.update { it.copy(phase = BlockPhase.Running) }
    }

    /**
     * From the Mission Intro: dismiss the briefing gate and reveal the lesson body
     * (up to the first interactive block). Called when the student taps "START MISSION".
     */
    fun startMission() {
        if (_uiState.value.phase !is BlockPhase.Intro) return
        goToBlock(currentIndex + 1)
    }

    /**
     * Advance to the NEXT page. Called by "Continue" on a read page (Reading) and
     * "Next Step" after a Correct answer. One block per page.
     */
    fun advance() {
        val phase = _uiState.value.phase
        if (phase !is BlockPhase.Correct && phase !is BlockPhase.Reading) return
        goToBlock(currentIndex + 1)
    }

    /** After an Incorrect phase: reset to Question for the same block. */
    fun retry() {
        _uiState.update {
            it.copy(phase = BlockPhase.Question, inputText = "", selectedChoice = null)
        }
    }

    // ── Core engine ───────────────────────────────────────────────────────────

    private fun applyInteraction(blockId: String, interaction: BlockInteraction) {
        val block          = lesson?.blocks?.firstOrNull { it.id == blockId } ?: return
        val updatedResults = _uiState.value.blockResults + (blockId to interaction)

        val newPhase = if (interaction.isCorrect)
            BlockPhase.Correct(interaction.input, interaction.output)
        else
            BlockPhase.Incorrect(interaction.input, interaction.output)

        _uiState.update {
            it.copy(
                blockResults   = updatedResults,
                phase          = newPhase,
                inputText      = "",
                selectedChoice = null,
            )
        }
        // On an incorrect answer we stay on the same page; the hint is shown in the
        // IncorrectBar and "Try again" returns to Question (no extra blocks inserted).
    }

    private fun applyFlowAction(action: FlowAction, fromBlockId: String?) {
        val l     = lesson ?: return
        val state = _uiState.value

        when (action) {
            is FlowAction.NextBlock -> {
                val fromIdx      = l.blocks.indexOfFirst { it.id == fromBlockId }
                val newVisible   = revealUpToNextInteractive(l.blocks, fromIdx + 1, state.visibleBlocks)
                val nextActiveId = newVisible
                    .drop(newVisible.indexOfFirst { it.id == fromBlockId } + 1)
                    .firstOrNull { it.isInteractive() }
                    ?.id
                val nowComplete  = checkLessonComplete(l, state.blockResults)

                _uiState.update {
                    it.copy(
                        visibleBlocks  = newVisible,
                        activeBlockId  = nextActiveId,
                        phase = when {
                            nowComplete          -> BlockPhase.Complete
                            nextActiveId != null -> BlockPhase.Question
                            else                 -> BlockPhase.Complete
                        },
                        isComplete     = it.isComplete || nowComplete,
                        inputText      = "",
                        selectedChoice = null,
                    )
                }
                if (nowComplete) persistCompletion(l)
            }

            is FlowAction.ShowHint -> {
                val fromIdx  = l.blocks.indexOfFirst { it.id == fromBlockId }
                val hintBlock = l.blocks.getOrNull(fromIdx + 1)
                    ?.takeIf { it is LessonBlock.Hint && it !in state.visibleBlocks }
                if (hintBlock != null) {
                    _uiState.update { it.copy(visibleBlocks = it.visibleBlocks + hintBlock) }
                }
            }

            is FlowAction.JumpTo -> {
                val target = l.blocks.firstOrNull { it.id == action.blockId } ?: return
                val newVisible = if (target in state.visibleBlocks) state.visibleBlocks
                                 else state.visibleBlocks + target
                _uiState.update {
                    it.copy(
                        visibleBlocks  = newVisible,
                        activeBlockId  = if (target.isInteractive()) target.id else state.activeBlockId,
                        inputText      = "",
                        selectedChoice = null,
                    )
                }
            }

            is FlowAction.InsertBlocks -> {
                val toAdd = action.blocks.filter { it !in state.visibleBlocks }
                _uiState.update { it.copy(visibleBlocks = it.visibleBlocks + toAdd) }
            }

            FlowAction.MarkComplete -> {
                _uiState.update { it.copy(isComplete = true, phase = BlockPhase.Complete) }
                persistCompletion(l)
            }

            FlowAction.Retry -> retry()

            FlowAction.ShowRecommendations -> {
                // Future: insert a recommendations block summarising failed topics
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun revealUpToFirstInteractive(
        all: List<LessonBlock>,
        alreadyVisible: List<LessonBlock>,
    ): List<LessonBlock> = revealUpToNextInteractive(all, 0, alreadyVisible)

    private fun revealUpToNextInteractive(
        all: List<LessonBlock>,
        startIndex: Int,
        alreadyVisible: List<LessonBlock>,
    ): List<LessonBlock> {
        val toAdd = mutableListOf<LessonBlock>()
        for (i in startIndex until all.size) {
            val block = all[i]
            if (block !in alreadyVisible) toAdd.add(block)
            if (block.isInteractive()) break
        }
        return alreadyVisible + toAdd
    }

    /**
     * Lesson is complete when every required interactive block (any type)
     * has a correct result. A theory lesson with only MultipleChoice questions
     * will complete correctly; no longer limited to CommandInput blocks.
     */
    private fun checkLessonComplete(
        l: Lesson,
        results: Map<String, BlockInteraction>,
    ): Boolean {
        val required = l.requiredInteractiveBlocks
        if (required.isEmpty()) return false
        return required.all { results[it.id]?.isCorrect == true }
    }

    private fun persistCompletion(l: Lesson) {
        viewModelScope.launch {
            runCatching { progressRepo.markComplete(courseId, l.id) }
            // Award XP for finishing the lesson (shared gamification singleton →
            // Home/Profile XP + streak update reflect it).
            runCatching {
                gamificationRepo.addXp(com.ethicalhacking.core.gamification.model.XpEvent.LESSON_COMPLETE)
            }
        }
    }

}
