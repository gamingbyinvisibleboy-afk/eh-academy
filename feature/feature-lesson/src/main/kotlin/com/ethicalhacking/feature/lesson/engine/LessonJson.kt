package com.ethicalhacking.feature.lesson.engine

import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Parses a declarative lesson JSON document into the engine [Lesson] model.
 *
 * This is the seam that makes lessons DATA, not code: any lesson — shipped in
 * app assets today, served from a backend tomorrow — is expressed as
 * `{ metadata + ordered blocks[] }` and rendered by the same engine and block
 * renderers as hand-written lessons. No Kotlin or recompile per lesson.
 *
 * Schema: see content-source/LESSON_SCHEMA.md.
 * A missing required field or an unknown block `type` throws
 * IllegalArgumentException; the asset loader catches it, logs, and skips the
 * one bad lesson so it can never crash startup. The build-time validator
 * (scripts/authoring/validate_lessons.py) catches these before they ship.
 */
object LessonJson {

    /** Parse one lesson document. @throws IllegalArgumentException on malformed input. */
    fun parse(json: String): Lesson {
        val o = runCatching { JsonParser.parseString(json).asJsonObject }
            .getOrElse { throw IllegalArgumentException("lesson is not a JSON object", it) }
        val blocks = o.arr("blocks").map { block(it.asJsonObject) }
        require(blocks.isNotEmpty()) { "lesson '${o.str("id")}' has no blocks" }
        return Lesson(
            id               = o.str("id"),
            title            = o.str("title"),
            blocks           = blocks,
            xpReward         = o.int("xpReward", 10),
            estimatedMinutes = o.int("estimatedMinutes", 3),
            tags             = o.strList("tags"),
            metadata         = LessonMetadata(
                courseId      = o.opt("courseId", ""),
                stage         = o.opt("module", o.opt("stage", "")),
                prerequisites = o.strList("prerequisites"),
                difficulty    = enumOrDefault(o.opt("difficulty", "BEGINNER"), Difficulty.BEGINNER),
                isPublished   = o.bool("isPublished", true),
                version       = o.int("version", 1),
            ),
        )
    }

    private fun block(b: JsonObject): LessonBlock {
        val id = b.str("id")
        return when (val type = b.str("type")) {
            "Mission"   -> LessonBlock.Mission(id, b.int("missionNumber", 1), b.str("objective"),
                b.opt("target", ""), b.opt("tool", ""), b.int("durationMin", 0),
                b.int("xpReward", 0), b.opt("briefing", ""))
            "Why"       -> LessonBlock.Why(id, b.opt("heading", "Why this matters"), b.str("body"))
            "Concept"   -> LessonBlock.Concept(id, b.str("title"), b.str("body"))
            "Theory"    -> LessonBlock.Theory(id, b.str("title"), b.str("body"))
            "Usage"     -> LessonBlock.Usage(id, b.str("description"), b.str("syntax"))
            "Example"   -> LessonBlock.Example(id, b.str("code"), b.opt("label", "Example"), b.optOrNull("output"))
            "RealWorld" -> LessonBlock.RealWorld(id, b.str("scenario"), b.str("relevance"))
            "Warning"   -> LessonBlock.Warning(id, b.str("text"))
            "Tip"       -> LessonBlock.Tip(id, b.str("text"))
            "Hint"      -> LessonBlock.Hint(id, b.str("text"))
            "Output"    -> LessonBlock.Output(id, b.str("text"), b.opt("label", "Output"),
                enumOrDefault(b.opt("format", "TERMINAL"), LessonBlock.OutputFormat.TERMINAL))
            "Solution"  -> LessonBlock.Solution(id, b.str("command"), b.str("explanation"))
            "Summary"   -> LessonBlock.Summary(id, b.opt("heading", "Key Takeaways"), b.strList("points"))

            "CommandInput" -> LessonBlock.CommandInput(
                id = id, prompt = b.str("prompt"), command = b.str("command"),
                expectedOutputContains = b.strList("expectedOutputContains"),
                hint = b.opt("hint", ""), isRequired = b.bool("isRequired", true),
                mode = enumOrDefault(b.opt("mode", "SINGLE_LINE"), LessonBlock.CommandInputMode.SINGLE_LINE),
                expectedLines = b.int("expectedLines", 1),
                matchStrategy = enumOrDefault(b.opt("matchStrategy", "PREFIX"), LessonBlock.MatchStrategy.PREFIX),
                alternateCommands = b.strList("alternateCommands"),
            )
            "TextQuestion" -> LessonBlock.TextQuestion(id, b.str("question"), b.str("correctAnswer"),
                b.bool("caseSensitive", false), b.opt("hint", ""), b.bool("isRequired", true))
            "MultipleChoice" -> LessonBlock.MultipleChoice(id, b.str("question"), b.strList("options"),
                b.int("correctIndex", 0), b.opt("explanation", ""), b.bool("isRequired", true))
            "Challenge" -> LessonBlock.Challenge(id, b.str("description"), b.strList("acceptedCommands"),
                b.opt("hint", ""), b.bool("isRequired", true))
            "Assessment" -> LessonBlock.Assessment(id, b.str("title"),
                b.arr("questions").map { block(it.asJsonObject) }, b.float("passMark", 0.8f),
                enumOrDefault(b.opt("scope", "LESSON"), AssessmentScope.LESSON))

            else -> throw IllegalArgumentException("Unknown lesson block type '$type' (block id=$id)")
        }
    }

    // ── JsonObject helpers ──────────────────────────────────────────────────────
    private fun JsonObject.str(key: String): String =
        if (has(key) && !get(key).isJsonNull) get(key).asString
        else throw IllegalArgumentException("missing required field '$key'")
    private fun JsonObject.opt(key: String, default: String): String =
        if (has(key) && !get(key).isJsonNull) get(key).asString else default
    private fun JsonObject.optOrNull(key: String): String? =
        if (has(key) && !get(key).isJsonNull) get(key).asString else null
    private fun JsonObject.int(key: String, default: Int): Int =
        if (has(key) && !get(key).isJsonNull) get(key).asInt else default
    private fun JsonObject.float(key: String, default: Float): Float =
        if (has(key) && !get(key).isJsonNull) get(key).asFloat else default
    private fun JsonObject.bool(key: String, default: Boolean): Boolean =
        if (has(key) && !get(key).isJsonNull) get(key).asBoolean else default
    private fun JsonObject.strList(key: String): List<String> =
        if (has(key) && get(key).isJsonArray) getAsJsonArray(key).map { it.asString } else emptyList()
    private fun JsonObject.arr(key: String) =
        if (has(key) && get(key).isJsonArray) getAsJsonArray(key) else com.google.gson.JsonArray()

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T =
        runCatching { enumValueOf<T>(name.uppercase()) }.getOrDefault(default)
}
