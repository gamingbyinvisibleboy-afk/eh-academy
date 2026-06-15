package com.ethicalhacking.core.registry

/**
 * Catalog of all UI screens, sections, and components.
 *
 * Allows Inspector and Tree View to discover every rendered surface
 * without reading source code. Every screen registers itself here at
 * app startup so the platform is self-describing.
 *
 * Registration pattern (from Application.onCreate):
 *
 *   UiComponentRegistry.register(
 *       UiComponentEntry("SCREEN.HOME", "Home Screen", "SCREEN.HOME", UiComponentType.SCREEN, ...),
 *       UiComponentEntry("HOME.TOPBAR", "Top App Bar", "SCREEN.HOME", UiComponentType.SECTION, parentId = "SCREEN.HOME"),
 *       UiComponentEntry("HOME.TOPBAR.SSH_STATUS", "SSH Status Chip", "SCREEN.HOME", UiComponentType.COMPONENT, parentId = "HOME.TOPBAR"),
 *   )
 *   RegistryHub.contribute(UiComponentRegistry.toPlatformEntries())
 */
object UiComponentRegistry {

    private val _components = mutableMapOf<String, UiComponentEntry>()
    val all: List<UiComponentEntry> get() = _components.values.toList()

    fun register(vararg components: UiComponentEntry) {
        components.forEach { _components[it.id] = it }
    }

    fun register(components: List<UiComponentEntry>) {
        components.forEach { _components[it.id] = it }
    }

    fun findById(id: String): UiComponentEntry? = _components[id]

    fun findByScreen(screenId: String): List<UiComponentEntry> =
        _components.values.filter { it.screenId == screenId }

    fun screens(): List<UiComponentEntry> =
        _components.values.filter { it.componentType == UiComponentType.SCREEN }

    fun toPlatformEntries(): List<PlatformEntry> =
        _components.values.map { it.toPlatformEntry() }

    fun clear() = _components.clear()
}

/**
 * Describes a rendered UI surface: screen, section, component, or action.
 *
 * [id]            — stable platform ID, e.g. HOME.TOPBAR.SSH_STATUS
 * [name]          — human-readable label shown in developer tools
 * [screenId]      — which screen owns this component
 * [componentType] — SCREEN / SECTION / COMPONENT / ACTION
 * [description]   — what this component does
 * [sourceFile]    — Kotlin file that defines this composable
 * [isDevOnly]     — only visible in debug builds
 * [parentId]      — parent in the hierarchy (null for screens)
 * [opens]         — interaction graph: stable IDs this element opens on tap
 *                   (a bottom sheet, dialog, or screen)
 */
data class UiComponentEntry(
    val id: String,
    val name: String,
    val screenId: String,
    val componentType: UiComponentType,
    val description: String = "",
    val sourceFile: String = "",
    val isDevOnly: Boolean = false,
    val parentId: String? = null,
    val opens: List<String> = emptyList(),
) {
    fun toPlatformEntry() = PlatformEntry(
        id = id,
        displayName = name,
        type = EntryType.UI_COMPONENT,
        parentId = parentId,
        description = description,
        sourceFile = sourceFile,
        isDevOnly = isDevOnly,
        metadata = mapOf(
            "screen" to screenId,
            "componentType" to componentType.name,
            "opens" to opens.joinToString(","),
        ),
    )
}

enum class UiComponentType { SCREEN, SECTION, COMPONENT, ACTION }
