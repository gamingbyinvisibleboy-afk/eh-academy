package com.ethicalhacking.feature.lesson.engine

/**
 * Every possible block a lesson can contain.
 *
 * A lesson is an ordered List<LessonBlock>. The engine renders them in the
 * defined order. Only Interactive subclasses require student input and drive
 * the lesson forward via FlowAction.
 *
 * ── How to add a new block type ───────────────────────────────────────────
 *
 * Read-only (no student input):
 *   1. Add a data class that extends LessonBlock directly.
 *   2. Add one case to the `when(block)` in BlockRenderers.kt.
 *   That is all — no changes to the engine or ViewModel.
 *
 * Interactive (requires student input):
 *   1. Add a data class that extends LessonBlock.Interactive.
 *      Override: id, isRequired, onSuccess, onFailure.
 *      Set requiresSsh = true if the block needs an SSH connection.
 *      Set requiresChoice = true if the block uses selectedChoice (not inputText).
 *      Override hint if the block has a hint to show on failure.
 *   2. Add one case to the `when(block)` in BlockRenderers.kt.
 *   3. Add one branch in LessonEngineViewModel.submitAnswer() or
 *      LessonEngineViewModel.onCommandExecuted() depending on the input type.
 *
 * The engine, ActionArea, and completion logic need NO changes.
 */
sealed class LessonBlock {

    abstract val id: String

    /**
     * Optional authoring and presentation data for this block.
     * All blocks carry a default empty [BlockMetadata] via this property.
     * A block class that needs non-default metadata adds:
     *
     *   override val metadata: BlockMetadata = BlockMetadata(),
     *
     * to its data class constructor. No other blocks need to change.
     */
    open val metadata: BlockMetadata get() = BlockMetadata()

    // ── Read-only informational blocks ────────────────────────────────────────

    /**
     * Mission briefing — the engaging opener of a lesson (page 1).
     *
     * Renders an ops-style "briefing" card instead of plain intro text:
     * a MISSION number, the objective, the target, quick stat chips
     * (tool / time / XP) and a short briefing line. Read-only; the
     * ActionBar advances it with a "START MISSION" Continue action.
     *
     * Authoring fields map straight from course-JSON data, so a briefing
     * can be generated for every lesson:
     *   [missionNumber] — lesson position in its module (1-based)
     *   [objective]     — what the learner will achieve (verb-first)
     *   [target]        — the thing they act on (e.g. "example.com"); blank hides the box
     *   [tool]          — primary tool/command (e.g. "whois"); blank hides the chip
     *   [durationMin]   — estimate, drives the ⏱ chip
     *   [xpReward]      — drives the ⚡ XP chip
     *   [briefing]      — one-paragraph hook explaining why it matters
     */
    data class Mission(
        override val id: String,
        val missionNumber: Int,
        val objective: String,
        val target: String = "",
        val tool: String = "",
        val durationMin: Int = 0,
        val xpReward: Int = 0,
        val briefing: String = "",
    ) : LessonBlock()

    data class Why(
        override val id: String,
        val heading: String = "Why this matters",
        val body: String,
    ) : LessonBlock()

    data class Concept(
        override val id: String,
        val title: String,
        val body: String,
    ) : LessonBlock()

    data class Theory(
        override val id: String,
        val title: String,
        val body: String,
    ) : LessonBlock()

    data class Usage(
        override val id: String,
        val description: String,
        val syntax: String,
    ) : LessonBlock()

    data class Example(
        override val id: String,
        val code: String,
        val label: String = "Example",
        val output: String? = null,
    ) : LessonBlock()

    data class RealWorld(
        override val id: String,
        val scenario: String,
        val relevance: String,
    ) : LessonBlock()

    data class Warning(
        override val id: String,
        val text: String,
    ) : LessonBlock()

    data class Tip(
        override val id: String,
        val text: String,
    ) : LessonBlock()

    /** Conditionally revealed by FlowAction.ShowHint after a failed attempt. */
    data class Hint(
        override val id: String,
        val text: String,
    ) : LessonBlock()

    /**
     * How an Output block's content should be visually presented.
     *
     * TERMINAL — monospace box with a green cursor/prompt aesthetic (shell output)
     * TREE     — indented tree structure (e.g. `find` or `ls -R` output)
     * TABLE    — pipe-delimited or aligned columns (e.g. `netstat -an`, `ps aux`)
     * CODE     — syntax-highlighted code block (e.g. a Python snippet result)
     * NETWORK  — colored IP/port pairs (e.g. nmap output)
     *
     * Default is TERMINAL — all existing lessons work without change.
     */
    enum class OutputFormat { TERMINAL, TREE, TABLE, CODE, NETWORK }

    data class Output(
        override val id: String,
        val text: String,
        val label: String = "Output",
        val format: OutputFormat = OutputFormat.TERMINAL,
    ) : LessonBlock()

    data class Solution(
        override val id: String,
        val command: String,
        val explanation: String,
    ) : LessonBlock()

    data class Summary(
        override val id: String,
        val heading: String = "Key Takeaways",
        val points: List<String>,
    ) : LessonBlock()

    // ── Interactive blocks ────────────────────────────────────────────────────
    //
    // All interactive blocks share four capabilities via the Interactive base:
    //
    //   isRequired    — counts toward lesson completion when true (default: true)
    //   onSuccess     — FlowAction applied when the student answers correctly
    //   onFailure     — FlowAction applied when the student answers incorrectly
    //   requiresSsh   — true if the block needs an active SSH connection
    //   requiresChoice — true if the block uses selectedChoice (MultipleChoice)
    //   hint          — text shown in the IncorrectBar; defaults to ""
    //
    // The ActionArea and engine read these properties generically.
    // Adding a new interactive block type does NOT require editing either.

    sealed class Interactive : LessonBlock() {
        abstract val isRequired: Boolean
        abstract val onSuccess: FlowAction
        abstract val onFailure: FlowAction
        open val requiresSsh: Boolean    get() = false
        open val requiresChoice: Boolean get() = false
        open val hint: String            get() = ""
    }

    /**
     * Defines the input experience for a CommandInput block.
     *
     * SINGLE_LINE — one command on one line (e.g. pwd, ls -la)
     * MULTI_LINE  — several commands, each on its own line (e.g. mkdir → cd → touch)
     * SCRIPT      — a full bash script in a code editor (e.g. #!/bin/bash …)
     */
    enum class CommandInputMode { SINGLE_LINE, MULTI_LINE, SCRIPT }

    /**
     * How the student's command is compared against [CommandInput.command].
     *
     * PREFIX — the student's input starts with the spec (default; allows extra flags)
     *          e.g. "ls -la /tmp" passes a spec of "ls"
     * EXACT  — student input must match the spec character-for-character
     * REGEX  — spec is a regular expression; student input must contain a match
     *          e.g. spec "pwd(-P)?" matches both "pwd" and "pwd -P"
     *
     * In all modes, [CommandInput.alternateCommands] are checked with the same
     * strategy as the primary [CommandInput.command], so "pwd or pwd -P" is:
     *   command = "pwd", alternateCommands = ["pwd -P"]
     */
    enum class MatchStrategy { PREFIX, EXACT, REGEX }

    /**
     * Student types a command executed via SSH.
     *
     * [command]               — the expected (or primary) command
     * [alternateCommands]     — additional accepted commands (any one is sufficient)
     * [matchStrategy]         — PREFIX / EXACT / REGEX (default PREFIX)
     * [expectedOutputContains]— stdout/stderr must contain all of these strings
     * [mode]                  — input UI style: SINGLE_LINE / MULTI_LINE / SCRIPT
     * [expectedLines]         — renderer height hint (lines visible at once)
     */
    data class CommandInput(
        override val id: String,
        val prompt: String,
        val command: String,
        val expectedOutputContains: List<String> = emptyList(),
        override val hint: String = "",
        override val isRequired: Boolean = true,
        val mode: CommandInputMode = CommandInputMode.SINGLE_LINE,
        val expectedLines: Int = 1,
        val matchStrategy: MatchStrategy = MatchStrategy.PREFIX,
        val alternateCommands: List<String> = emptyList(),
        override val onSuccess: FlowAction = FlowAction.NextBlock,
        override val onFailure: FlowAction = FlowAction.ShowHint,
    ) : Interactive() {
        override val requiresSsh: Boolean get() = true
    }

    /**
     * Student types a short text answer (no SSH needed).
     * Example: "What does pwd stand for?"
     */
    data class TextQuestion(
        override val id: String,
        val question: String,
        val correctAnswer: String,
        val caseSensitive: Boolean = false,
        override val hint: String = "",
        override val isRequired: Boolean = true,
        override val onSuccess: FlowAction = FlowAction.NextBlock,
        override val onFailure: FlowAction = FlowAction.ShowHint,
    ) : Interactive()

    /**
     * Multiple-choice question.
     * [options]      — displayed choices
     * [correctIndex] — 0-based index of the correct answer
     * [explanation]  — shown after the student answers (regardless of correctness)
     */
    data class MultipleChoice(
        override val id: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String = "",
        override val isRequired: Boolean = true,
        override val onSuccess: FlowAction = FlowAction.NextBlock,
        override val onFailure: FlowAction = FlowAction.ShowHint,
    ) : Interactive() {
        override val requiresChoice: Boolean get() = true
        override val hint: String            get() = explanation
    }

    /**
     * Free-form challenge: task description only, no guided steps.
     * Any command in [acceptedCommands] is a correct answer.
     */
    data class Challenge(
        override val id: String,
        val description: String,
        val acceptedCommands: List<String>,
        override val hint: String = "",
        override val isRequired: Boolean = true,
        override val onSuccess: FlowAction = FlowAction.NextBlock,
        override val onFailure: FlowAction = FlowAction.ShowHint,
    ) : Interactive() {
        override val requiresSsh: Boolean get() = true
    }

    /**
     * Assessment: a mini-test used for the skip system.
     * [passMark] — fraction of questions that must be correct (e.g. 0.8 = 80%)
     * [scope]    — what is unlocked when the assessment is passed
     * onPass/onFail map to onSuccess/onFailure for the engine.
     */
    data class Assessment(
        override val id: String,
        val title: String,
        val questions: List<LessonBlock>,
        val passMark: Float = 0.8f,
        val scope: AssessmentScope = AssessmentScope.LESSON,
        val onPass: FlowAction = FlowAction.MarkComplete,
        val onFail: FlowAction = FlowAction.ShowRecommendations,
    ) : Interactive() {
        override val isRequired: Boolean get() = true
        override val onSuccess: FlowAction get() = onPass
        override val onFailure: FlowAction get() = onFail
    }
}

/**
 * What an Assessment unlocks when passed.
 */
enum class AssessmentScope { LESSON, MODULE, COURSE, STAGE }

/** True when a block requires student interaction to advance the lesson. */
fun LessonBlock.isInteractive(): Boolean = this is LessonBlock.Interactive
