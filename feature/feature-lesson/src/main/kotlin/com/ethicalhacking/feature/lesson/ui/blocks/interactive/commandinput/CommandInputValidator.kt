package com.ethicalhacking.feature.lesson.ui.blocks.interactive.commandinput

import com.ethicalhacking.feature.lesson.engine.LessonBlock

/**
 * Stateless validator for CommandInput and Challenge blocks.
 *
 * MatchStrategy routing:
 *   PREFIX — [commandMatchesSpec]: exact, or student input starts with spec + whitespace.
 *            Extra flags are allowed ("ls -la" passes spec "ls").
 *   EXACT  — character-for-character match after trimming whitespace.
 *   REGEX  — spec is a Kotlin [Regex]; student input must contain a match.
 *            Safe: a malformed regex returns false rather than throwing.
 *
 * AlternateCommands: any command in the list is checked with the same strategy.
 * The primary [CommandInput.command] OR any alternate is sufficient for a pass.
 *
 * OutputContains: applied after command matching — ALL strings must appear in output.
 */
internal object CommandInputValidator {

    fun isCorrect(block: LessonBlock.CommandInput, command: String, output: String): Boolean {
        val trimmed = command.trim()

        val commandMatch = when (block.mode) {
            LessonBlock.CommandInputMode.SINGLE_LINE ->
                matchesAny(block.matchStrategy, trimmed, block.command, block.alternateCommands)
            LessonBlock.CommandInputMode.MULTI_LINE  ->
                multiLineMatches(command, block.command) ||
                    block.alternateCommands.any { multiLineMatches(command, it) }
            LessonBlock.CommandInputMode.SCRIPT      ->
                scriptMatches(command, block.command) ||
                    block.alternateCommands.any { scriptMatches(command, it) }
        }

        val outputMatch = block.expectedOutputContains.isEmpty() ||
            block.expectedOutputContains.all { output.contains(it, ignoreCase = true) }

        return commandMatch && outputMatch
    }

    /** Used by the Challenge path in LessonEngineViewModel. */
    fun commandMatchesSpec(executed: String, spec: String): Boolean {
        val e = executed.trim()
        val s = spec.trim()
        return e == s ||
            e.startsWith("$s ") ||
            e.startsWith("$s\t") ||
            (s.contains("&&") && e == s) ||
            (e.split(" ")[0] == s.split(" ")[0] && e.startsWith(s))
    }

    // ── Internal ──────────────────────────────────────────────────────────────

    private fun matchesAny(
        strategy: LessonBlock.MatchStrategy,
        executed: String,
        primary: String,
        alternates: List<String>,
    ): Boolean {
        if (matchCommand(strategy, executed, primary)) return true
        return alternates.any { matchCommand(strategy, executed, it.trim()) }
    }

    private fun matchCommand(
        strategy: LessonBlock.MatchStrategy,
        executed: String,
        spec: String,
    ): Boolean = when (strategy) {
        LessonBlock.MatchStrategy.PREFIX -> commandMatchesSpec(executed, spec)
        LessonBlock.MatchStrategy.EXACT  -> executed.trim() == spec.trim()
        LessonBlock.MatchStrategy.REGEX  -> runCatching {
            Regex(spec.trim()).containsMatchIn(executed.trim())
        }.getOrDefault(false)
    }

    private fun multiLineMatches(executed: String, spec: String): Boolean {
        val execLines = executed.lines().map { it.trim() }.filter { it.isNotBlank() }
        val specLines = spec.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (execLines.size < specLines.size) return false
        return specLines.indices.all { i -> commandMatchesSpec(execLines[i], specLines[i]) }
    }

    private fun scriptMatches(executed: String, spec: String): Boolean =
        executed.trim() == spec.trim() || executed.trim().startsWith(spec.trim())
}
