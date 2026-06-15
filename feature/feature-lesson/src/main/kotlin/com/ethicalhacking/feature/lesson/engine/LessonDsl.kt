package com.ethicalhacking.feature.lesson.engine

/**
 * DSL for authoring lessons without touching engine code.
 *
 * Usage:
 *
 *   val LESSON_PWD = lesson("pwd", "Understanding pwd") {
 *       xpReward       = 15
 *       estimatedMinutes = 3
 *       tags           = listOf("linux", "navigation", "basics")
 *
 *       why("w1", "Knowing where you are in the filesystem is fundamental.")
 *
 *       concept("c1", "The pwd command",
 *           "pwd stands for Print Working Directory...")
 *
 *       example("ex1", code = "pwd", output = "/home/student")
 *
 *       commandInput("ci1", "Print your current working directory", "pwd") {
 *           hint = "Type exactly: pwd"
 *           expectedOutputContains += "/"
 *           alternateCommands      += "pwd -P"
 *       }
 *
 *       summary("s1",
 *           "pwd shows your current directory",
 *           "It always returns an absolute path starting with /",
 *       )
 *   }
 */
@DslMarker
annotation class LessonDsl

// ── Entry point ───────────────────────────────────────────────────────────────

fun lesson(id: String, title: String, init: LessonScope.() -> Unit): Lesson =
    LessonScope(id, title).apply(init).build()

// ── Lesson scope ──────────────────────────────────────────────────────────────

@LessonDsl
class LessonScope(private val id: String, private val title: String) {
    var xpReward: Int = 10
    var estimatedMinutes: Int = 3
    var tags: List<String> = emptyList()

    // ── Curriculum metadata ───────────────────────────────────────────────────
    var courseId: String = ""
    var stage: String = ""
    var prerequisites: List<String> = emptyList()
    var difficulty: Difficulty = Difficulty.BEGINNER
    var isPublished: Boolean = true
    var version: Int = 1

    private val blocks = mutableListOf<LessonBlock>()

    // ── Block inclusion (lesson-first architecture) ───────────────────────────
    //
    // When each lesson lives in its own folder and blocks are defined in
    // separate files, use include() to assemble the final lesson from
    // pre-built block objects rather than defining blocks inline.
    //
    //   val LESSON_PWD = lesson(Metadata.ID, Metadata.TITLE) {
    //       include(WhyBlock)
    //       include(ConceptBlock)
    //       include(CommandBlock)
    //       include(SummaryBlock)
    //   }

    /** Adds a single pre-built block to the lesson in the current position. */
    fun include(block: LessonBlock) {
        blocks += block
    }

    /** Adds multiple pre-built blocks in the order given. */
    fun include(vararg blocks: LessonBlock) {
        this.blocks.addAll(blocks)
    }

    // ── Section grouping ──────────────────────────────────────────────────────
    //
    // Sections are a content-authoring concept only. The engine sees a flat
    // List<LessonBlock> — sections are invisible at runtime.
    //
    // Use sections when a lesson has 15+ blocks and benefits from logical
    // grouping in its folder structure. Small lessons use blocks/ directly.
    //
    //   section("Introduction") { include(WhyBlock); include(ConceptBlock) }
    //   section("Practice")     { include(CommandBlock); include(HintBlock) }

    fun section(name: String, init: SectionScope.() -> Unit) {
        SectionScope(name, blocks).apply(init)
    }

    // ── Read-only blocks ──────────────────────────────────────────────────────

    fun why(id: String, body: String, heading: String = "Why this matters") {
        blocks += LessonBlock.Why(id = id, heading = heading, body = body)
    }

    fun concept(id: String, title: String, body: String) {
        blocks += LessonBlock.Concept(id = id, title = title, body = body)
    }

    fun theory(id: String, title: String, body: String) {
        blocks += LessonBlock.Theory(id = id, title = title, body = body)
    }

    fun usage(id: String, description: String, syntax: String) {
        blocks += LessonBlock.Usage(id = id, description = description, syntax = syntax)
    }

    fun example(
        id: String,
        code: String,
        label: String = "Example",
        output: String? = null,
    ) {
        blocks += LessonBlock.Example(id = id, code = code, label = label, output = output)
    }

    fun realWorld(id: String, scenario: String, relevance: String) {
        blocks += LessonBlock.RealWorld(id = id, scenario = scenario, relevance = relevance)
    }

    fun warning(id: String, text: String) {
        blocks += LessonBlock.Warning(id = id, text = text)
    }

    fun tip(id: String, text: String) {
        blocks += LessonBlock.Tip(id = id, text = text)
    }

    fun hint(id: String, text: String) {
        blocks += LessonBlock.Hint(id = id, text = text)
    }

    fun output(
        id: String,
        text: String,
        label: String = "Output",
        format: LessonBlock.OutputFormat = LessonBlock.OutputFormat.TERMINAL,
    ) {
        blocks += LessonBlock.Output(id = id, text = text, label = label, format = format)
    }

    fun solution(id: String, command: String, explanation: String) {
        blocks += LessonBlock.Solution(id = id, command = command, explanation = explanation)
    }

    /** [points] are the bullet items shown in the summary card. */
    fun summary(id: String, vararg points: String, heading: String = "Key Takeaways") {
        blocks += LessonBlock.Summary(id = id, heading = heading, points = points.toList())
    }

    // ── Interactive blocks ────────────────────────────────────────────────────

    fun commandInput(
        id: String,
        prompt: String,
        command: String,
        init: CommandInputConfig.() -> Unit = {},
    ) {
        val cfg = CommandInputConfig().apply(init)
        blocks += LessonBlock.CommandInput(
            id                     = id,
            prompt                 = prompt,
            command                = command,
            expectedOutputContains = cfg.expectedOutputContains,
            hint                   = cfg.hint,
            isRequired             = cfg.isRequired,
            mode                   = cfg.mode,
            expectedLines          = cfg.expectedLines,
            matchStrategy          = cfg.matchStrategy,
            alternateCommands      = cfg.alternateCommands,
            onSuccess              = cfg.onSuccess,
            onFailure              = cfg.onFailure,
        )
    }

    fun multipleChoice(
        id: String,
        question: String,
        vararg options: String,
        correctIndex: Int,
        init: MultipleChoiceConfig.() -> Unit = {},
    ) {
        val cfg = MultipleChoiceConfig().apply(init)
        blocks += LessonBlock.MultipleChoice(
            id           = id,
            question     = question,
            options      = options.toList(),
            correctIndex = correctIndex,
            explanation  = cfg.explanation,
            isRequired   = cfg.isRequired,
            onSuccess    = cfg.onSuccess,
            onFailure    = cfg.onFailure,
        )
    }

    fun textQuestion(
        id: String,
        question: String,
        correctAnswer: String,
        init: TextQuestionConfig.() -> Unit = {},
    ) {
        val cfg = TextQuestionConfig().apply(init)
        blocks += LessonBlock.TextQuestion(
            id            = id,
            question      = question,
            correctAnswer = correctAnswer,
            caseSensitive = cfg.caseSensitive,
            hint          = cfg.hint,
            isRequired    = cfg.isRequired,
            onSuccess     = cfg.onSuccess,
            onFailure     = cfg.onFailure,
        )
    }

    fun challenge(
        id: String,
        description: String,
        vararg acceptedCommands: String,
        init: ChallengeConfig.() -> Unit = {},
    ) {
        val cfg = ChallengeConfig().apply(init)
        blocks += LessonBlock.Challenge(
            id               = id,
            description      = description,
            acceptedCommands = acceptedCommands.toList(),
            hint             = cfg.hint,
            isRequired       = cfg.isRequired,
            onSuccess        = cfg.onSuccess,
            onFailure        = cfg.onFailure,
        )
    }

    /**
     * [questions] is a plain list of blocks — use raw constructors or nested
     * lesson { } builders for complex assessments.
     */
    fun assessment(
        id: String,
        title: String,
        questions: List<LessonBlock>,
        init: AssessmentConfig.() -> Unit = {},
    ) {
        val cfg = AssessmentConfig().apply(init)
        blocks += LessonBlock.Assessment(
            id        = id,
            title     = title,
            questions = questions,
            passMark  = cfg.passMark,
            scope     = cfg.blockScope,
            onPass    = cfg.onPass,
            onFail    = cfg.onFail,
        )
    }

    internal fun build(): Lesson = Lesson(
        id               = id,
        title            = title,
        blocks           = blocks.toList(),
        xpReward         = xpReward,
        estimatedMinutes = estimatedMinutes,
        tags             = tags,
        metadata         = LessonMetadata(
            courseId      = courseId,
            stage         = stage,
            prerequisites = prerequisites,
            difficulty    = difficulty,
            isPublished   = isPublished,
            version       = version,
        ),
    )
}

// ── Interactive block config scopes ──────────────────────────────────────────
//
// Each scope exposes only the optional / override-worthy fields.
// Required fields (id, prompt, command, …) are positional params on the
// parent LessonScope function — they're content, not configuration.

@LessonDsl
class CommandInputConfig {
    val expectedOutputContains: MutableList<String> = mutableListOf()
    val alternateCommands: MutableList<String> = mutableListOf()
    var hint: String = ""
    var isRequired: Boolean = true
    var mode: LessonBlock.CommandInputMode = LessonBlock.CommandInputMode.SINGLE_LINE
    var expectedLines: Int = 1
    var matchStrategy: LessonBlock.MatchStrategy = LessonBlock.MatchStrategy.PREFIX
    var onSuccess: FlowAction = FlowAction.NextBlock
    var onFailure: FlowAction = FlowAction.ShowHint
}

@LessonDsl
class MultipleChoiceConfig {
    var explanation: String = ""
    var isRequired: Boolean = true
    var onSuccess: FlowAction = FlowAction.NextBlock
    var onFailure: FlowAction = FlowAction.ShowHint
}

@LessonDsl
class TextQuestionConfig {
    var caseSensitive: Boolean = false
    var hint: String = ""
    var isRequired: Boolean = true
    var onSuccess: FlowAction = FlowAction.NextBlock
    var onFailure: FlowAction = FlowAction.ShowHint
}

@LessonDsl
class ChallengeConfig {
    var hint: String = ""
    var isRequired: Boolean = true
    var onSuccess: FlowAction = FlowAction.NextBlock
    var onFailure: FlowAction = FlowAction.ShowHint
}

@LessonDsl
class AssessmentConfig {
    var passMark: Float = 0.8f
    /** Which scope is unlocked when the assessment is passed. */
    var blockScope: AssessmentScope = AssessmentScope.LESSON
    var onPass: FlowAction = FlowAction.MarkComplete
    var onFail: FlowAction = FlowAction.ShowRecommendations
}

// ── Section scope ─────────────────────────────────────────────────────────────
//
// A SectionScope adds blocks to the parent lesson's block list in order.
// It intentionally exposes only include() — sections are defined in their
// own files and assembled here. For inline one-off blocks, use the parent
// LessonScope's DSL functions before or after the section() call.

@LessonDsl
class SectionScope(val name: String, private val lessonBlocks: MutableList<LessonBlock>) {
    fun include(block: LessonBlock) { lessonBlocks += block }
    fun include(vararg blocks: LessonBlock) { lessonBlocks.addAll(blocks) }
}
