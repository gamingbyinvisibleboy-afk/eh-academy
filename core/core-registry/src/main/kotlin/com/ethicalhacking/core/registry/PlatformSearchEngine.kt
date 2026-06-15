package com.ethicalhacking.core.registry

/**
 * Single point of access for all platform search and stats queries.
 *
 * UI screens must never query RegistryHub or individual registries directly.
 * All reads go through PlatformSearchEngine so that future indexing,
 * caching, or ranking can be added here without changing any screen.
 */
object PlatformSearchEngine {

    fun search(query: String, filter: EntryType? = null): List<PlatformEntry> {
        if (query.length < 2) return emptyList()
        val raw = RegistryHub.search(query)
        return if (filter == null) raw else raw.filter { it.type == filter }
    }

    fun stats(): PlatformStats {
        val all = RegistryHub.all
        val byType = all.groupBy { it.type }
        return PlatformStats(
            total           = all.size,
            courses         = byType[EntryType.COURSE]?.size ?: 0,
            lessons         = byType[EntryType.LESSON]?.size ?: 0,
            blocks          = byType[EntryType.BLOCK]?.size ?: 0,
            interactiveBlocks = byType[EntryType.BLOCK]?.count { "interactive" in it.tags } ?: 0,
            features        = byType[EntryType.FEATURE]?.size ?: 0,
            uiComponents    = byType[EntryType.UI_COMPONENT]?.size ?: 0,
        )
    }
}

data class PlatformStats(
    val total: Int,
    val courses: Int,
    val lessons: Int,
    val blocks: Int,
    val interactiveBlocks: Int,
    val features: Int,
    val uiComponents: Int,
) {
    val isHealthy: Boolean get() = total > 0
    val hasLessons: Boolean get() = lessons > 0
    val hasBlocks: Boolean get() = blocks > 0
    val hasFeatures: Boolean get() = features > 0
}
