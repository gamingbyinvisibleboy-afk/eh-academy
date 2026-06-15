package com.ethicalhacking.core.registry

/**
 * Describes a navigable screen in the application.
 *
 * Every screen registers itself here so that the Interactive Preview,
 * Inspector, and Platform Search can discover it without reading source code.
 *
 * [id]             — stable dot-separated identifier, e.g. SCREEN.HOME
 * [route]          — NavGraph route string, e.g. "home" or "lesson/{courseId}/{lessonId}"
 * [title]          — human-readable name shown in the preview and developer tools
 * [description]    — one sentence about what this screen does
 * [icon]           — emoji icon shown in navigation and the preview browser
 * [tags]           — searchable labels for PlatformSearchEngine
 * [sourceFile]     — Kotlin file that defines the screen's root composable
 * [isDevOnly]      — true when the screen is hidden in release builds
 * [requiresAuth]   — true when the screen requires a signed-in user
 * [previewProvider]— name of the Compose @Preview function for this screen
 *                    Used by Roborazzi to generate full-screen screenshots
 * [components]     — stable IDs of top-level UI components on this screen
 *                    (TopBar, BottomNav, content area) for Inspector hierarchy
 * [navigatesTo]    — interaction graph: stable IDs of screens/courses this
 *                    screen can navigate to (mirrors AppNavGraph edges)
 * [version]        — increment when screen layout or purpose changes meaningfully
 */
data class ScreenEntry(
    val id: String,
    val route: String,
    val title: String,
    val description: String = "",
    val icon: String = "📱",
    val tags: List<String> = emptyList(),
    val sourceFile: String = "",
    val isDevOnly: Boolean = false,
    val requiresAuth: Boolean = false,
    val previewProvider: String = "",
    val components: List<String> = emptyList(),
    val navigatesTo: List<String> = emptyList(),
    val version: Int = 1,
) {
    fun toPlatformEntry() = PlatformEntry(
        id = id,
        displayName = title,
        type = EntryType.SCREEN,
        description = description,
        tags = tags,
        sourceFile = sourceFile,
        isDevOnly = isDevOnly,
        version = version,
        metadata = mapOf(
            "route" to route,
            "icon" to icon,
            "previewProvider" to previewProvider,
            "navigatesTo" to navigatesTo.joinToString(","),
        ),
    )
}
