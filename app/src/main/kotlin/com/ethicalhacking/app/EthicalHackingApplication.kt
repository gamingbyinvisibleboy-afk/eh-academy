package com.ethicalhacking.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import com.ethicalhacking.core.registry.CourseRegistry
import com.ethicalhacking.core.registry.EntryType
import com.ethicalhacking.core.registry.FeatureEntry
import com.ethicalhacking.core.registry.FeatureRegistry
import com.ethicalhacking.core.registry.PlatformEntry
import com.ethicalhacking.core.registry.RegistryHub
import com.ethicalhacking.core.registry.UiComponentEntry
import com.ethicalhacking.core.registry.UiComponentRegistry
import com.ethicalhacking.core.registry.UiComponentType
import com.ethicalhacking.core.common.crash.GlobalExceptionHandler
import com.ethicalhacking.core.common.crash.CrashReporter
import com.ethicalhacking.core.work.NotificationChannels
import com.ethicalhacking.core.work.WorkScheduler
import com.ethicalhacking.app.navigation.courseEntries
import com.ethicalhacking.core.terminal.TerminalConnectionRegistry
import com.ethicalhacking.core.terminal.ssh.SshConnectionFactory
import com.ethicalhacking.feature.lesson.engine.BlockRegistry
import com.ethicalhacking.feature.lesson.engine.LessonAssetLoader
import com.ethicalhacking.feature.lesson.engine.LessonRegistry
import com.ethicalhacking.feature.debuglab.courses.termuxexplorer.lessons.TERMUX_EXPLORER_LESSONS

@HiltAndroidApp
class EthicalHackingApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        GlobalExceptionHandler.install(this)

        // ── Content registries ─────────────────────────────────────────────────
        CourseRegistry.register(*courseEntries.toTypedArray())
        LessonRegistry.register(TERMUX_EXPLORER_LESSONS) // legacy Kotlin lessons (still supported)
        // Lessons-as-data: auto-discover every JSON lesson under assets/lessons/ (the
        // scalable path — no per-course list or registration code). One line, forever.
        LessonAssetLoader.registerAll(this)

        // ── Terminal ───────────────────────────────────────────────────────────
        TerminalConnectionRegistry.register(SshConnectionFactory())

        // ── Platform features ──────────────────────────────────────────────────
        registerFeatures()

        // ── UI component catalog ───────────────────────────────────────────────
        registerUiComponents()

        // ── Contribute all registries to RegistryHub ───────────────────────────
        contributeToRegistryHub()

        // ── Background work ────────────────────────────────────────────────────
        NotificationChannels.createAll(this)
        WorkScheduler.scheduleStreakReminder(this)
        WorkScheduler.scheduleDailyChallengeReset(this)
        WorkScheduler.scheduleLeagueReset(this)
    }

    // ── Feature registry ───────────────────────────────────────────────────────

    private fun registerFeatures() {
        FeatureRegistry.register(
            FeatureEntry(
                id = "FEATURE.LESSON_ENGINE",
                name = "Lesson Engine",
                description = "Block-based interactive lesson renderer with SSH command execution and flow actions.",
                version = 2,
                tags = listOf("lessons", "engine", "core"),
            ),
            FeatureEntry(
                id = "FEATURE.SSH_TERMINAL",
                name = "SSH Terminal",
                description = "JSCH-backed SSH client supporting password and private-key auth, channelFlow streaming.",
                version = 1,
                tags = listOf("ssh", "terminal", "network"),
            ),
            FeatureEntry(
                id = "FEATURE.GLOBAL_CONNECTION",
                name = "Global SSH Connection",
                description = "App-wide SSH connection state shared across all screens via GlobalConnectionViewModel.",
                version = 1,
                tags = listOf("ssh", "state", "global"),
            ),
            FeatureEntry(
                id = "FEATURE.COURSE_REGISTRY",
                name = "Course Registry",
                description = "Runtime discovery of all courses. Courses register themselves at startup.",
                version = 1,
                tags = listOf("registry", "course", "discovery"),
            ),
            FeatureEntry(
                id = "FEATURE.LESSON_REGISTRY",
                name = "Lesson Registry",
                description = "Runtime discovery of all lessons. Automatically feeds BlockRegistry on register().",
                version = 2,
                tags = listOf("registry", "lesson", "discovery"),
            ),
            FeatureEntry(
                id = "FEATURE.BLOCK_REGISTRY",
                name = "Block Registry",
                description = "Runtime index of every LessonBlock across all lessons with stable platform IDs.",
                version = 1,
                tags = listOf("registry", "block", "discovery"),
            ),
            FeatureEntry(
                id = "FEATURE.REGISTRY_HUB",
                name = "Registry Hub",
                description = "Single source of truth aggregating all registries. Powers Inspector, Tree View, and Search.",
                version = 1,
                tags = listOf("registry", "hub", "discovery"),
            ),
            FeatureEntry(
                id = "FEATURE.PLATFORM_INSPECTOR",
                name = "Platform Inspector",
                description = "Dev-only overlay for tapping any composable to see its stable ID, type, and metadata.",
                isDevOnly = true,
                version = 1,
                tags = listOf("developer", "inspector", "debug"),
            ),
            FeatureEntry(
                id = "FEATURE.PLATFORM_TREE",
                name = "Platform Tree",
                description = "Dev-only hierarchical browser of all registered platform objects.",
                isDevOnly = true,
                version = 1,
                tags = listOf("developer", "tree", "debug"),
            ),
            FeatureEntry(
                id = "FEATURE.PLATFORM_SEARCH",
                name = "Platform Search",
                description = "Dev-only cross-registry search by ID, name, tag, and metadata.",
                isDevOnly = true,
                version = 1,
                tags = listOf("developer", "search", "debug"),
            ),
            FeatureEntry(
                id = "FEATURE.PLATFORM_SEARCH_ENGINE",
                name = "Platform Search Engine",
                description = "Isolated search interface. All UI queries go through PlatformSearchEngine — never directly to RegistryHub or individual registries.",
                isDevOnly = true,
                version = 1,
                tags = listOf("developer", "search", "engine", "isolation"),
            ),
            FeatureEntry(
                id = "FEATURE.GAMIFICATION",
                name = "Gamification",
                description = "XP, levels, streaks, and leaderboard backed by GamificationRepository.",
                version = 1,
                tags = listOf("xp", "streak", "gamification"),
            ),
            FeatureEntry(
                id = "FEATURE.PROGRESS_TRACKING",
                name = "Progress Tracking",
                description = "DataStore-backed per-course lesson completion tracking via ProgressRepository.",
                version = 1,
                tags = listOf("progress", "completion", "datastore"),
            ),
        )
    }

    // ── UI component registry ──────────────────────────────────────────────────

    private fun registerUiComponents() {
        UiComponentRegistry.register(
            // ── Home Screen ──────────────────────────────────────────────────
            // (SCREEN.HOME itself is the ScreenEntry in ScreenRegistry — not
            // re-registered here as a component, which would duplicate the node.)
            UiComponentEntry(
                id = "HOME.TOPBAR",
                name = "Top App Bar",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.SECTION,
                description = "Course switcher icon, app title, ConnectionStatusChip, Search icon, Settings icon.",
                sourceFile = "feature/feature-home/HomeScreen.kt",
                parentId = "SCREEN.HOME",
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.LOGO",
                name = "App Logo",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.COMPONENT,
                description = "Title block: \"> EH_ACADEMY\" wordmark with version/tagline subtitle.",
                sourceFile = "feature/feature-home/HomeTopBar.kt",
                parentId = "HOME.TOPBAR",
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER",
                name = "Course Switcher",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.COMPONENT,
                description = "Tappable icon showing active course emoji. Opens CourseSwitcherSheet bottom sheet.",
                sourceFile = "feature/feature-home/HomeTopBar.kt",
                parentId = "HOME.TOPBAR",
                opens = listOf("HOME.TOPBAR.COURSE_SWITCHER.SHEET"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                name = "Course Switcher Sheet",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.SECTION,
                description = "Bottom sheet that opens on tapping the course switcher — a zigzag path of glowing course cards; tap one to switch the active course and jump into it.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER",
            ),
            // ── Course switcher cards ───────────────────────────────────────────
            // Each card is a UI node that OPENS the canonical course content node
            // (COURSE.X). The card keeps a UI-scoped id under the sheet; it does NOT
            // become the course's identity — the course's single permanent id stays
            // COURSE.PENTEST, etc. The opens edge wires the switcher into the course
            // tree so no card is a dead leaf.
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.PENTEST",
                name = "Course card — Penetration Testing",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Penetration Testing.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.PENTEST"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.RECON",
                name = "Course card — Reconnaissance & OSINT",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Reconnaissance & OSINT.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.RECON"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.NETWORK",
                name = "Course card — Network Security",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Network Security.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.NETWORK"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.WEBAPP",
                name = "Course card — Web App Security",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Web App Security.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.WEBAPP"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.WIRELESS",
                name = "Course card — Wireless Security",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Wireless Security.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.WIRELESS"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.REDTEAM",
                name = "Course card — Red Teaming",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Red Teaming.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.REDTEAM"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.FORENSICS",
                name = "Course card — Digital Forensics",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Digital Forensics.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.FORENSICS"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.MALWARE",
                name = "Course card — Malware Analysis",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Malware Analysis.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.MALWARE"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.CRYPTO",
                name = "Course card — Cryptography",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Cryptography.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.CRYPTO"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.SOCIAL",
                name = "Course card — Social Engineering",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens Social Engineering.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.SOCIAL"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.DEBUG_LAB",
                name = "Course card — Terminal Debug Lab",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Glowing zigzag card in the switcher sheet. Tapping it switches the active course to and opens the Terminal Debug Lab.",
                sourceFile = "feature/feature-home/CourseSwitcherSheet.kt",
                parentId = "HOME.TOPBAR.COURSE_SWITCHER.SHEET",
                opens = listOf("COURSE.DEBUG_LAB"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.SSH_STATUS",
                name = "SSH Status Chip",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.COMPONENT,
                description = "ConnectionStatusChip showing live SSH connection state. Taps to ConnectionBottomSheet.",
                sourceFile = "feature/feature-terminal/ConnectionStatusChip.kt",
                parentId = "HOME.TOPBAR",
                opens = listOf("HOME.TOPBAR.SSH_STATUS.SHEET"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.SSH_STATUS.STATE.CONNECTED",
                name = "SSH Status Chip — Connected state",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.COMPONENT,
                description = "State variant: the SSH chip while connected — green dot, monospace host:port address and live uptime instead of the idle \"SSH\" label.",
                sourceFile = "feature/feature-terminal/ConnectionStatusChip.kt",
                parentId = "HOME.TOPBAR.SSH_STATUS",
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.SSH_STATUS.SHEET",
                name = "SSH Connection Sheet",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.SECTION,
                description = "Bottom sheet that opens on tapping the SSH chip — live status card, quick presets (Termux / SSH port 22), saved profiles, host/port/username/password form, Connect button.",
                sourceFile = "feature/feature-terminal/ConnectionBottomSheet.kt",
                parentId = "HOME.TOPBAR.SSH_STATUS",
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.SSH_STATUS.SHEET.STATE.CONNECTED",
                name = "SSH Connection Sheet — Connected state",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.SECTION,
                description = "State variant: the connection sheet while connected — green Connected status card with user@host, uptime row, and a Disconnect button (the form is hidden).",
                sourceFile = "feature/feature-terminal/ConnectionBottomSheet.kt",
                parentId = "HOME.TOPBAR.SSH_STATUS.SHEET",
            ),
            UiComponentEntry(
                id = "HOME.SECTION_CARD",
                name = "Section Card",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.SECTION,
                description = "The single Duolingo-style section card on the home screen, directly above the active course's hex lesson path. It names the CURRENT module (the topic owning the next unfinished lesson, e.g. \"MODULE 2 · Files & Directories\") and always reflects the ACTIVE course, updating in place when you switch courses (title, accent colour, module progress). A solid rounded card on a darker 3D bottom lip, split by a vertical divider into two tappable containers: the left text zone and the right guidebook button.",
                sourceFile = "core/core-ui/components/SectionCard.kt",
                parentId = "SCREEN.HOME",
            ),
            UiComponentEntry(
                id = "HOME.SECTION_CARD.JUMP",
                name = "Section Card — Jump zone",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Left container of the section card — the current module name and its lessons-done count. Tapping it enters the active course's path.",
                sourceFile = "core/core-ui/components/SectionCard.kt",
                parentId = "HOME.SECTION_CARD",
                opens = listOf("HOME.SECTION_CARD"),
            ),
            UiComponentEntry(
                id = "HOME.SECTION_CARD.GUIDEBOOK",
                name = "Section Card — Guidebook button",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "Right container of the section card — a guidebook/notes icon button. Tapping it opens this course's lesson notes.",
                sourceFile = "core/core-ui/components/SectionCard.kt",
                parentId = "HOME.SECTION_CARD",
                opens = listOf("SCREEN.NOTES"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.SEARCH",
                name = "Search Button",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "IconButton navigating to Routes.SEARCH.",
                sourceFile = "feature/feature-home/HomeScreen.kt",
                parentId = "HOME.TOPBAR",
                opens = listOf("SCREEN.SEARCH"),
            ),
            UiComponentEntry(
                id = "HOME.TOPBAR.SETTINGS",
                name = "Settings Button",
                screenId = "SCREEN.HOME",
                componentType = UiComponentType.ACTION,
                description = "IconButton navigating to Routes.SETTINGS.",
                sourceFile = "feature/feature-home/HomeScreen.kt",
                parentId = "HOME.TOPBAR",
                opens = listOf("SCREEN.SETTINGS"),
            ),

            // ── Lesson Engine Screen ─────────────────────────────────────────
            // (SCREEN.LESSON itself is the ScreenEntry in ScreenRegistry — not
            // re-registered here as a component, which would duplicate the node.)
            UiComponentEntry(
                id = "LESSON.TOPBAR",
                name = "Lesson Top Bar",
                screenId = "SCREEN.LESSON",
                componentType = UiComponentType.SECTION,
                description = "Lesson title, back button, SSH connection status chip.",
                sourceFile = "feature/feature-lesson/ui/LessonEngineScreen.kt",
                parentId = "SCREEN.LESSON",
            ),
            UiComponentEntry(
                id = "LESSON.ACTION_BAR",
                name = "Action Area",
                screenId = "SCREEN.LESSON",
                componentType = UiComponentType.SECTION,
                description = "Pinned bottom area. Shows Run/Check/Continue/Retry/Complete buttons based on BlockPhase.",
                sourceFile = "feature/feature-lesson/ui/LessonEngineScreen.kt",
                parentId = "SCREEN.LESSON",
            ),
            UiComponentEntry(
                id = "LESSON.ACTION_BAR.RUN_BUTTON",
                name = "Run Command Button",
                screenId = "SCREEN.LESSON",
                componentType = UiComponentType.ACTION,
                description = "Executes the typed SSH command. Disabled when not connected or input is blank.",
                sourceFile = "feature/feature-lesson/ui/LessonEngineScreen.kt",
                parentId = "LESSON.ACTION_BAR",
            ),
            UiComponentEntry(
                id = "LESSON.ACTION_BAR.CHECK_BUTTON",
                name = "Check Answer Button",
                screenId = "SCREEN.LESSON",
                componentType = UiComponentType.ACTION,
                description = "Submits a non-SSH answer (TextQuestion, MultipleChoice).",
                sourceFile = "feature/feature-lesson/ui/LessonEngineScreen.kt",
                parentId = "LESSON.ACTION_BAR",
            ),
            UiComponentEntry(
                id = "LESSON.ACTION_BAR.CONTINUE_BUTTON",
                name = "Continue Button",
                screenId = "SCREEN.LESSON",
                componentType = UiComponentType.ACTION,
                description = "Advances to the next block after a correct answer.",
                sourceFile = "feature/feature-lesson/ui/LessonEngineScreen.kt",
                parentId = "LESSON.ACTION_BAR",
            ),

            // ── Debug Lab Screen ─────────────────────────────────────────────
            UiComponentEntry(
                id = "SCREEN.DEBUG_LAB",
                name = "Debug Lab Screen",
                screenId = "SCREEN.DEBUG_LAB",
                componentType = UiComponentType.SCREEN,
                description = "Dev course overview with engine-preview lessons, legacy zigzag lessons, and developer tools.",
                sourceFile = "feature/feature-debug-lab/DebugLabScreen.kt",
                isDevOnly = true,
                opens = listOf("DEBUG_LAB.DIALOG.RESET_PROGRESS", "SCREEN.DEVELOPER_TOOLS"),
            ),
            UiComponentEntry(
                id = "SCREEN.DEVELOPER_TOOLS",
                name = "Developer Tools Screen",
                screenId = "SCREEN.DEVELOPER_TOOLS",
                componentType = UiComponentType.SCREEN,
                description = "Hub for Platform Tree, Platform Search, Inspector, and registry health.",
                sourceFile = "feature/feature-debug-lab/developer/DeveloperToolsScreen.kt",
                isDevOnly = true,
                opens = listOf("SCREEN.PLATFORM_TREE", "SCREEN.PLATFORM_SEARCH"),
            ),
            UiComponentEntry(
                id = "SCREEN.PLATFORM_TREE",
                name = "Platform Tree Screen",
                screenId = "SCREEN.PLATFORM_TREE",
                componentType = UiComponentType.SCREEN,
                description = "Hierarchical browser of all RegistryHub entries. Expand/collapse, search, copy ID.",
                sourceFile = "feature/feature-debug-lab/developer/PlatformTreeScreen.kt",
                isDevOnly = true,
            ),
            UiComponentEntry(
                id = "SCREEN.PLATFORM_SEARCH",
                name = "Platform Search Screen",
                screenId = "SCREEN.PLATFORM_SEARCH",
                componentType = UiComponentType.SCREEN,
                description = "Cross-registry search across IDs, names, tags, metadata. Filter by EntryType.",
                sourceFile = "feature/feature-debug-lab/developer/PlatformSearchScreen.kt",
                isDevOnly = true,
            ),

            // ── Shared design-system components (reusable across screens) ─────
            UiComponentEntry(
                id = "COMPONENT.COURSE_CARD",
                name = "Course Card",
                screenId = "SHARED",
                componentType = UiComponentType.COMPONENT,
                description = "Reusable course tile: icon, title, subtitle, progress bar, lesson count.",
                sourceFile = "core/core-ui/components/CourseCard.kt",
                parentId = "APP.COMPONENTS",
            ),
            UiComponentEntry(
                id = "COMPONENT.COURSE_CARD.ICON",
                name = "Course Icon",
                screenId = "SHARED",
                componentType = UiComponentType.COMPONENT,
                description = "Course emoji glyph.",
                sourceFile = "core/core-ui/components/CourseCard.kt",
                parentId = "COMPONENT.COURSE_CARD",
            ),
            UiComponentEntry(
                id = "COMPONENT.COURSE_CARD.TITLE",
                name = "Course Title",
                screenId = "SHARED",
                componentType = UiComponentType.COMPONENT,
                description = "Course name text, accent-coloured, single line ellipsised.",
                sourceFile = "core/core-ui/components/CourseCard.kt",
                parentId = "COMPONENT.COURSE_CARD",
            ),
            UiComponentEntry(
                id = "COMPONENT.COURSE_CARD.PROGRESS_BAR",
                name = "Course Progress Bar",
                screenId = "SHARED",
                componentType = UiComponentType.COMPONENT,
                description = "EHProgressBar showing fraction of lessons completed.",
                sourceFile = "core/core-ui/components/EHProgressBar.kt",
                parentId = "COMPONENT.COURSE_CARD",
            ),

            // ── Dialogs & sheets (interaction-triggered UI) ───────────────────
            UiComponentEntry(
                id = "SETTINGS.DIALOG.CLEAR_PROGRESS",
                name = "Clear Progress Dialog",
                screenId = "SCREEN.SETTINGS",
                componentType = UiComponentType.SECTION,
                description = "Confirmation dialog that opens on tapping \"Clear All Progress\" — Clear All (destructive) or Cancel.",
                sourceFile = "feature/feature-settings/SettingsScreen.kt",
                parentId = "SCREEN.SETTINGS",
            ),
            UiComponentEntry(
                id = "DEBUG_LAB.DIALOG.RESET_PROGRESS",
                name = "Reset Progress Dialog",
                screenId = "SCREEN.DEBUG_LAB",
                componentType = UiComponentType.SECTION,
                description = "Confirmation dialog that opens on tapping the reset icon in the Debug Lab top bar — Reset or Cancel.",
                sourceFile = "feature/feature-debug-lab/DebugLabScreen.kt",
                parentId = "SCREEN.DEBUG_LAB",
                isDevOnly = true,
            ),
            UiComponentEntry(
                id = "FEATURE.PLATFORM_INSPECTOR.SHEET",
                name = "Inspector Panel Sheet",
                screenId = "SCREEN.DEVELOPER_TOOLS",
                componentType = UiComponentType.SECTION,
                description = "Bottom sheet that opens on tapping an inspectable element in inspector mode — stable ID with copy action, name, type, parent, description, source, tags, metadata, version.",
                sourceFile = "feature/feature-debug-lab/developer/PlatformInspector.kt",
                parentId = "FEATURE.PLATFORM_INSPECTOR",
                isDevOnly = true,
            ),
            UiComponentEntry(
                id = "COMPONENT.UNLOCK_DIALOG",
                name = "Unlock Course Dialog",
                screenId = "SHARED",
                componentType = UiComponentType.SECTION,
                description = "Course-purchase prompt: \"Unlock <course>\" with price, Buy and Cancel actions. Shared billing component.",
                sourceFile = "core/core-billing/ui/UnlockDialog.kt",
                parentId = "APP.COMPONENTS",
            ),
            UiComponentEntry(
                id = "GDPR.DIALOG.DELETE_ACCOUNT",
                name = "Delete Account Dialog",
                screenId = "SCREEN.GDPR",
                componentType = UiComponentType.SECTION,
                description = "Confirmation dialog that opens from \"Delete my account\" → Delete — Delete permanently (destructive) or Cancel.",
                sourceFile = "feature/feature-legal/GdprScreen.kt",
                parentId = "SCREEN.GDPR",
            ),
            UiComponentEntry(
                id = "TERMINAL_PROFILE.DIALOG.DELETE",
                name = "Delete Profile Dialog",
                screenId = "SCREEN.TERMINAL_PROFILE",
                componentType = UiComponentType.SECTION,
                description = "Confirmation dialog that opens from a profile card's delete action — disconnects and removes the profile.",
                sourceFile = "feature/feature-terminal/TerminalProfileScreen.kt",
                parentId = "SCREEN.TERMINAL_PROFILE",
            ),

            // ── Screen state variants & sections (Placement / Onboarding / Mission / Drill) ──
            UiComponentEntry(
                id = "SCREEN.ONBOARDING.GOAL_PICKER",
                name = "Daily Goal Picker",
                screenId = "SCREEN.ONBOARDING",
                componentType = UiComponentType.SECTION,
                description = "Last onboarding pager page — three selectable daily-goal cards (Casual 1/day, Regular 3/day, Intense 5/day); the selected card is highlighted with a check.",
                sourceFile = "feature/feature-onboarding/OnboardingScreen.kt",
                parentId = "SCREEN.ONBOARDING",
            ),
            UiComponentEntry(
                id = "SCREEN.PLACEMENT.STATE.RESULT",
                name = "Placement Test — Result state",
                screenId = "SCREEN.PLACEMENT",
                componentType = UiComponentType.SECTION,
                description = "State variant: after question 10 — big score (n / 10), suggested-start course card (0–3 pentest, 4–6 network, 7–10 advanced), Start button to Home.",
                sourceFile = "feature/feature-onboarding/PlacementScreen.kt",
                parentId = "SCREEN.PLACEMENT",
                opens = listOf("SCREEN.HOME"),
            ),
            UiComponentEntry(
                id = "SCREEN.MISSION_DETAIL.STATE.COMPLETE",
                name = "Mission Detail — XP reveal state",
                screenId = "SCREEN.MISSION_DETAIL",
                componentType = UiComponentType.SECTION,
                description = "State variant: after the final mission step — Mission Complete header, big +XP card, Claim & Continue back to Missions.",
                sourceFile = "feature/feature-missions/MissionDetailScreen.kt",
                parentId = "SCREEN.MISSION_DETAIL",
                opens = listOf("SCREEN.MISSIONS"),
            ),
            UiComponentEntry(
                id = "SCREEN.DRILL.HEARTS",
                name = "Hearts Row",
                screenId = "SCREEN.DRILL",
                componentType = UiComponentType.COMPONENT,
                description = "Top-bar lives indicator — five hearts, filled red while remaining, dimmed outline when lost.",
                sourceFile = "feature/feature-drill/DrillScreen.kt",
                parentId = "SCREEN.DRILL",
            ),
            UiComponentEntry(
                id = "SCREEN.DRILL.INPUT",
                name = "Terminal Command Input",
                screenId = "SCREEN.DRILL",
                componentType = UiComponentType.COMPONENT,
                description = "Monospace single-line terminal input ($ prompt label, green text on dark field) where the drill answer command is typed.",
                sourceFile = "feature/feature-drill/DrillScreen.kt",
                parentId = "SCREEN.DRILL",
            ),
            UiComponentEntry(
                id = "SCREEN.DRILL.STATE.FEEDBACK",
                name = "Command Drill — Feedback state",
                screenId = "SCREEN.DRILL",
                componentType = UiComponentType.SECTION,
                description = "State variant: after Submit — the feedback card replaces the Submit button (✓ Correct +XP or ✗ Not quite with the expected command), explanation, Next drill.",
                sourceFile = "feature/feature-drill/DrillScreen.kt",
                parentId = "SCREEN.DRILL",
                opens = listOf("SCREEN.DRILL"),
            ),
            UiComponentEntry(
                id = "SCREEN.DRILL.FEEDBACK",
                name = "Feedback Card",
                screenId = "SCREEN.DRILL",
                componentType = UiComponentType.COMPONENT,
                description = "The correct/wrong result card — verdict + XP badge, explanation text, Next drill button.",
                sourceFile = "feature/feature-drill/DrillScreen.kt",
                parentId = "SCREEN.DRILL.STATE.FEEDBACK",
            ),
        )
    }

    // ── RegistryHub contributions ──────────────────────────────────────────────

    private fun contributeToRegistryHub() {
        // Courses
        RegistryHub.contribute(CourseRegistry.toPlatformEntries())

        // Lessons — derive PlatformEntry from LessonRegistry
        val lessonEntries = LessonRegistry.all.map { lesson ->
            val courseKey = lesson.metadata.courseId.uppercase().replace("-", "_")
            val lessonKey = lesson.id.uppercase().replace("-", "_")
            PlatformEntry(
                id          = "LESSON.$lessonKey",
                displayName = lesson.title,
                type        = EntryType.LESSON,
                parentId    = "COURSE.$courseKey".takeIf { lesson.metadata.courseId.isNotBlank() },
                description = "${lesson.estimatedMinutes}min · ${lesson.metadata.difficulty.name.lowercase()} · ${lesson.tags.joinToString(", ")}",
                tags        = lesson.tags,
                version     = lesson.metadata.version,
                metadata    = buildMap {
                    put("lessonId", lesson.id)
                    put("courseId", lesson.metadata.courseId)
                    put("stage", lesson.metadata.stage)
                    put("difficulty", lesson.metadata.difficulty.name)
                    put("xpReward", lesson.xpReward.toString())
                    put("estimatedMinutes", lesson.estimatedMinutes.toString())
                    put("blockCount", lesson.blocks.size.toString())
                    put("interactiveCount", lesson.interactiveBlocks.size.toString())
                    put("published", lesson.metadata.isPublished.toString())
                },
            )
        }
        RegistryHub.contribute(lessonEntries)

        // Blocks — derive PlatformEntry from BlockRegistry
        val blockEntries = BlockRegistry.all.map { block ->
            val lessonKey = block.lessonId.uppercase().replace("-", "_")
            PlatformEntry(
                id          = block.platformId,
                displayName = "${block.blockType} [${block.blockId}]",
                type        = EntryType.BLOCK,
                parentId    = "LESSON.$lessonKey",
                description = if (block.isInteractive) "Interactive block (order ${block.orderIndex})" else "Read-only block (order ${block.orderIndex})",
                tags        = listOf(block.blockType.lowercase(), if (block.isInteractive) "interactive" else "readonly"),
                metadata    = mapOf(
                    "blockId"       to block.blockId,
                    "blockType"     to block.blockType,
                    "lessonId"      to block.lessonId,
                    "courseId"      to block.courseId,
                    "isInteractive" to block.isInteractive.toString(),
                    "orderIndex"    to block.orderIndex.toString(),
                ),
            )
        }
        RegistryHub.contribute(blockEntries)

        // Features
        RegistryHub.contribute(FeatureRegistry.toPlatformEntries())

        // UI components
        RegistryHub.contribute(UiComponentRegistry.toPlatformEntries())
    }
}
