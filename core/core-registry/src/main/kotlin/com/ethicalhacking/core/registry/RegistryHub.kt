package com.ethicalhacking.core.registry

/**
 * Single source of truth for all registered platform objects.
 *
 * Each registry contributes [PlatformEntry] items here at app startup.
 * Inspector, Tree View, and Search all read from this hub.
 *
 * Usage pattern (from Application.onCreate):
 *
 *   RegistryHub.contribute(CourseRegistry.toPlatformEntries())
 *   RegistryHub.contribute(lessonEntries)
 *   RegistryHub.contribute(FeatureRegistry.toPlatformEntries())
 *   RegistryHub.contribute(UiComponentRegistry.toPlatformEntries())
 *
 * The hub never pulls from registries automatically — contributions are
 * always explicit and happen in startup order.
 */
object RegistryHub {

    private val _entries = mutableListOf<PlatformEntry>()
    val all: List<PlatformEntry> get() = _entries.toList()

    fun contribute(entries: List<PlatformEntry>) {
        _entries += entries
    }

    fun contribute(vararg entries: PlatformEntry) {
        _entries += entries.toList()
    }

    // ── Queries ────────────────────────────────────────────────────────────────

    fun findById(id: String): PlatformEntry? = _entries.firstOrNull { it.id == id }

    fun findByType(type: EntryType): List<PlatformEntry> =
        _entries.filter { it.type == type }

    fun findChildren(parentId: String): List<PlatformEntry> =
        _entries.filter { it.parentId == parentId }

    fun search(query: String): List<PlatformEntry> =
        _entries.filter { it.matchesQuery(query) }

    fun totalCount(): Int = _entries.size

    // ── Tree ───────────────────────────────────────────────────────────────────

    /**
     * Builds a hierarchical tree of all entries grouped by [EntryType].
     * Returns one root node per type that has at least one entry.
     * Entries whose [PlatformEntry.parentId] points to an existing entry
     * are nested under that parent; orphaned entries become top-level roots.
     */
    fun buildTree(): List<PlatformTreeNode> {
        val byId = _entries.associateBy { it.id }

        // Entries that have a valid parent get attached there; all others are roots
        val roots = _entries.filter { it.parentId == null || it.parentId !in byId }
        return roots
            .map { buildNode(it, byId) }
            .sortedWith(compareBy({ it.entry.type.ordinal }, { it.entry.id }))
    }

    private fun buildNode(
        entry: PlatformEntry,
        byId: Map<String, PlatformEntry>,
    ): PlatformTreeNode {
        val children = _entries
            .filter { it.parentId == entry.id }
            .map { buildNode(it, byId) }
            .sortedWith(compareBy({ it.entry.type.ordinal }, { it.entry.id }))
        return PlatformTreeNode(entry = entry, children = children)
    }

    /** Removes all contributions. Intended for use in tests only. */
    fun clear() = _entries.clear()
}

// ── Tree node ──────────────────────────────────────────────────────────────────

/**
 * One node in the platform hierarchy tree.
 * Built lazily by [RegistryHub.buildTree]; never persisted.
 */
data class PlatformTreeNode(
    val entry: PlatformEntry,
    val children: List<PlatformTreeNode> = emptyList(),
) {
    val hasChildren: Boolean get() = children.isNotEmpty()
}
