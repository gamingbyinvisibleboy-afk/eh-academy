package com.ethicalhacking.core.registry

/**
 * Generic, serializable descriptor for any registered platform object.
 *
 * Every registry contributes [PlatformEntry] items to [RegistryHub].
 * Inspector, Tree View, and Search all operate on these entries — they
 * never depend on module-specific types like Lesson or LessonBlock.
 *
 * ID conventions:
 *   Human-readable · Hierarchical · Dot-separated · Permanent
 *
 *   COURSE.TERMUX_EXPLORER
 *   LESSON.PWD
 *   LESSON.PWD.BLOCK.COMMAND_INPUT
 *   LESSON.PWD.BLOCK.COMMAND_INPUT.RUN_BUTTON
 *   HOME.TOPBAR.SSH_STATUS
 *   FEATURE.LESSON_ENGINE
 */
data class PlatformEntry(
    val id: String,
    val displayName: String,
    val type: EntryType,
    val parentId: String? = null,
    val description: String = "",
    val tags: List<String> = emptyList(),
    val metadata: Map<String, String> = emptyMap(),
    val sourceFile: String = "",
    val isDevOnly: Boolean = false,
    val version: Int = 1,
) {
    fun matchesQuery(query: String): Boolean {
        if (query.isBlank()) return true
        val q = query.trim().lowercase()
        return id.lowercase().contains(q)
            || displayName.lowercase().contains(q)
            || description.lowercase().contains(q)
            || tags.any { it.lowercase().contains(q) }
            || metadata.values.any { it.lowercase().contains(q) }
    }
}

/**
 * The full hierarchy of object types in the platform.
 *
 * APP → MODULE → SCREEN → SECTION → COMPONENT
 * COURSE → CURRICULUM_MODULE → LESSON → BLOCK → SUB_COMPONENT → ACTION
 * FEATURE, UI_COMPONENT
 *
 * The hierarchy may expand. Architecture must not assume fixed depth.
 */
enum class EntryType {
    APP,
    MODULE,
    SCREEN,
    SECTION,
    COMPONENT,
    COURSE,
    CURRICULUM_MODULE,
    LESSON,
    BLOCK,
    SUB_COMPONENT,
    ACTION,
    FEATURE,
    UI_COMPONENT,
}
