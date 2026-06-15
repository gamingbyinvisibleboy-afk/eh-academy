package com.ethicalhacking.feature.lesson.engine

import android.content.Context
import android.util.Log

/**
 * Auto-discovers data lessons shipped in app assets and registers them.
 *
 * Drop a `*.json` lesson anywhere under `assets/lessons/` (any subfolders) and
 * it loads at startup — no aggregator list, no per-course registration code.
 * This is the runtime half of "lessons-as-data": pair it with [LessonJson].
 *
 * One bad lesson never crashes startup — it is logged and skipped (the
 * build-time validator, scripts/authoring/validate_lessons.py, is the gate).
 *
 * Server-ready: swap this source for a network/CDN fetch that yields the same
 * JSON strings into [LessonJson.parse]; nothing else changes.
 */
object LessonAssetLoader {

    private const val TAG = "LessonAssetLoader"
    private const val ROOT = "lessons"

    /** Parse every lesson JSON under assets/lessons/ (recursively). */
    fun loadAll(context: Context): List<Lesson> {
        val out = mutableListOf<Lesson>()
        walk(context, ROOT, out)
        Log.i(TAG, "loaded ${out.size} data lesson(s) from assets/$ROOT")
        return out
    }

    /** Load + register all asset lessons into [LessonRegistry] (also feeds BlockRegistry). */
    fun registerAll(context: Context) {
        LessonRegistry.register(loadAll(context))
    }

    private fun walk(context: Context, dir: String, out: MutableList<Lesson>) {
        val entries = runCatching { context.assets.list(dir) }.getOrNull() ?: return
        for (name in entries) {
            val path = "$dir/$name"
            val children = runCatching { context.assets.list(path) }.getOrNull()
            if (!children.isNullOrEmpty()) {
                walk(context, path, out)                       // subdirectory
            } else if (name.endsWith(".json")) {
                runCatching {
                    val json = context.assets.open(path).bufferedReader().use { it.readText() }
                    out += LessonJson.parse(json)
                }.onFailure { Log.e(TAG, "skipping bad lesson asset '$path': ${it.message}") }
            }
        }
    }
}
