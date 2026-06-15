package com.ethicalhacking.core.registry

/**
 * Catalog of all platform features.
 *
 * Features describe capabilities of the platform itself — things like
 * the lesson engine, SSH terminal, cloud labs, AI tutor, etc.
 * They are not content (courses/lessons) — they are infrastructure.
 *
 * Registration pattern (from Application.onCreate):
 *
 *   FeatureRegistry.register(
 *       FeatureEntry("FEATURE.LESSON_ENGINE", "Lesson Engine", ...),
 *       FeatureEntry("FEATURE.SSH_TERMINAL", "SSH Terminal", ...),
 *   )
 *   RegistryHub.contribute(FeatureRegistry.toPlatformEntries())
 */
object FeatureRegistry {

    private val _features = mutableMapOf<String, FeatureEntry>()
    val all: List<FeatureEntry> get() = _features.values.toList()

    fun register(vararg features: FeatureEntry) {
        features.forEach { _features[it.id] = it }
    }

    fun register(features: List<FeatureEntry>) {
        features.forEach { _features[it.id] = it }
    }

    fun findById(id: String): FeatureEntry? = _features[id]

    fun enabled(): List<FeatureEntry> = _features.values.filter { it.isEnabled }

    fun toPlatformEntries(): List<PlatformEntry> =
        _features.values.map { it.toPlatformEntry() }

    fun clear() = _features.clear()
}

/**
 * Describes a single platform capability.
 *
 * [id]          — stable dot-separated identifier, e.g. FEATURE.SSH_TERMINAL
 * [name]        — human-readable name shown in developer tools
 * [description] — one sentence about what this feature does
 * [isEnabled]   — runtime toggle (can be feature-flagged)
 * [isDevOnly]   — not visible to students; only in debug builds
 * [version]     — increment when behaviour changes; ID stays the same
 * [tags]        — searchable labels, e.g. ["ssh", "terminal", "core"]
 */
data class FeatureEntry(
    val id: String,
    val name: String,
    val description: String = "",
    val isEnabled: Boolean = true,
    val isDevOnly: Boolean = false,
    val version: Int = 1,
    val tags: List<String> = emptyList(),
) {
    fun toPlatformEntry() = PlatformEntry(
        id = id,
        displayName = name,
        type = EntryType.FEATURE,
        description = description,
        tags = tags,
        isDevOnly = isDevOnly,
        version = version,
        metadata = mapOf(
            "enabled" to isEnabled.toString(),
            "devOnly" to isDevOnly.toString(),
            "version" to version.toString(),
        ),
    )
}
