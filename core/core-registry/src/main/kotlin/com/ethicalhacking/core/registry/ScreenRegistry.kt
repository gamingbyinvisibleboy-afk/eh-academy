package com.ethicalhacking.core.registry

/**
 * Catalog of every navigable screen in the application.
 *
 * Screens register here so the Interactive Preview, Inspector,
 * and Platform Search can discover them without reading source code.
 *
 * Registration from Application.onCreate:
 *
 *   ScreenRegistry.registerAll()                         // registers built-in screens
 *   RegistryHub.contribute(ScreenRegistry.toPlatformEntries())
 *
 * Course-specific lesson screens are generated dynamically from
 * [CourseRegistry] and [LessonRegistry] — they do not need entries here.
 */
object ScreenRegistry {

    private val _screens = mutableMapOf<String, ScreenEntry>()
    val all: List<ScreenEntry> get() = _screens.values.toList()

    fun register(vararg screens: ScreenEntry) {
        screens.forEach { _screens[it.id] = it }
    }

    fun register(screens: List<ScreenEntry>) {
        screens.forEach { _screens[it.id] = it }
    }

    fun findById(id: String): ScreenEntry? = _screens[id]

    fun findByRoute(route: String): ScreenEntry? = _screens.values.firstOrNull { it.route == route }

    fun primary(): List<ScreenEntry> = _screens.values.filter { !it.isDevOnly }

    fun devOnly(): List<ScreenEntry> = _screens.values.filter { it.isDevOnly }

    fun toPlatformEntries(): List<PlatformEntry> = _screens.values.map { it.toPlatformEntry() }

    fun clear() = _screens.clear()

    /**
     * Registers the full set of built-in application screens.
     * Called once from EthicalHackingApplication.onCreate().
     */
    fun registerAll() {
        register(
            // ── Primary screens ────────────────────────────────────────────────

            ScreenEntry(
                id = "SCREEN.HOME",
                route = "home",
                title = "Home",
                description = "Main landing — shows the ACTIVE course's hex lesson path with a current-module section card on top; the course switcher updates it in place (no navigation). Streak, XP, quick navigation in the top bar.",
                icon = "🏠",
                tags = listOf("home", "courses", "progress", "landing", "streak"),
                sourceFile = "feature/feature-home/src/main/kotlin/com/ethicalhacking/feature/home/HomeScreen.kt",
                previewProvider = "HomeScreenPreview",
                components = listOf("HOME.TOPBAR", "HOME.COURSE_LIST", "HOME.BOTTOM_NAV"),
                navigatesTo = listOf(
                    "COURSE.DEBUG_LAB", "COURSE.PENTEST", "COURSE.RECON", "COURSE.NETWORK",
                    "COURSE.WEBAPP", "COURSE.WIRELESS", "COURSE.REDTEAM", "COURSE.FORENSICS",
                    "COURSE.MALWARE", "COURSE.CRYPTO", "COURSE.SOCIAL",
                    "SCREEN.SEARCH", "SCREEN.PROFILE", "SCREEN.SETTINGS",
                    "SCREEN.LEADERBOARD", "SCREEN.BOOKMARKS", "SCREEN.ALL_NOTES",
                    "SCREEN.TERMUX_SETUP",
                ),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.LESSON",
                route = "lesson/{courseId}/{lessonId}",
                title = "Lesson",
                description = "Lesson engine — renders blocks in section order, drives interactive flow via SSH",
                icon = "📖",
                tags = listOf("lesson", "blocks", "interactive", "ssh", "engine", "xp", "terminal"),
                sourceFile = "feature/feature-lesson/src/main/kotlin/com/ethicalhacking/feature/lesson/ui/LessonEngineScreen.kt",
                previewProvider = "LessonScreenPreview",
                components = listOf("LESSON.TOPBAR", "LESSON.BLOCK_LIST", "LESSON.ACTION_BAR"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.PATH",
                route = "path",
                title = "Learning Path",
                description = "Visual curriculum map — all courses, stages, and progress at a glance",
                icon = "🗺️",
                tags = listOf("path", "curriculum", "courses", "progress", "map"),
                sourceFile = "feature/feature-path/src/main/kotlin/com/ethicalhacking/feature/path/PathScreen.kt",
                previewProvider = "PathScreenPreview",
                navigatesTo = listOf(
                    "COURSE.DEBUG_LAB", "COURSE.PENTEST", "COURSE.RECON", "COURSE.NETWORK",
                    "COURSE.WEBAPP", "COURSE.WIRELESS", "COURSE.REDTEAM", "COURSE.FORENSICS",
                    "COURSE.MALWARE", "COURSE.CRYPTO", "COURSE.SOCIAL",
                    "SCREEN.PROFILE",
                ),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.MISSIONS",
                route = "missions",
                title = "Missions",
                description = "Daily and weekly missions for XP bonuses and engagement",
                icon = "🎯",
                tags = listOf("missions", "daily", "weekly", "xp", "goals"),
                sourceFile = "feature/feature-missions/src/main/kotlin/com/ethicalhacking/feature/missions/MissionsScreen.kt",
                previewProvider = "MissionsScreenPreview",
                navigatesTo = listOf("SCREEN.MISSION_DETAIL"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.PROFILE",
                route = "profile",
                title = "Profile",
                description = "User profile — XP level, badges, streak, course completion history",
                icon = "👤",
                tags = listOf("profile", "xp", "level", "badges", "streak", "user"),
                sourceFile = "feature/feature-profile/src/main/kotlin/com/ethicalhacking/feature/profile/ProfileScreen.kt",
                previewProvider = "ProfileScreenPreview",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.ACHIEVEMENTS",
                route = "achievements",
                title = "Achievements",
                description = "Badge collection and achievement unlock history",
                icon = "🏆",
                tags = listOf("achievements", "badges", "unlocks", "gamification"),
                sourceFile = "feature/feature-achievements/src/main/kotlin/com/ethicalhacking/feature/achievements/AchievementsScreen.kt",
                previewProvider = "AchievementsScreenPreview",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.SEARCH",
                route = "search",
                title = "Search",
                description = "Global search across lessons, courses, blocks, and features",
                icon = "🔍",
                tags = listOf("search", "find", "discover", "lessons", "courses"),
                sourceFile = "feature/feature-search/src/main/kotlin/com/ethicalhacking/feature/search/SearchScreen.kt",
                previewProvider = "SearchScreenPreview",
                navigatesTo = listOf(
                    "COURSE.DEBUG_LAB", "COURSE.PENTEST", "COURSE.RECON", "COURSE.NETWORK",
                    "COURSE.WEBAPP", "COURSE.WIRELESS", "COURSE.REDTEAM", "COURSE.FORENSICS",
                    "COURSE.MALWARE", "COURSE.CRYPTO", "COURSE.SOCIAL",
                ),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.SETTINGS",
                route = "settings",
                title = "Settings",
                description = "App preferences — theme, notifications, SSH config, accessibility",
                icon = "⚙️",
                tags = listOf("settings", "preferences", "config", "ssh", "notifications"),
                sourceFile = "feature/feature-settings/src/main/kotlin/com/ethicalhacking/feature/settings/SettingsScreen.kt",
                previewProvider = "SettingsScreenPreview",
                navigatesTo = listOf(
                    "SCREEN.PROFILE", "SCREEN.CONNECTION_DEBUG",
                    "SCREEN.TERMUX_SETUP", "SCREEN.TERMINAL_DEBUG",
                    "SCREEN.SESSION_DEBUG", "SCREEN.VERIFICATION_DEBUG",
                    "SETTINGS.DIALOG.CLEAR_PROGRESS",
                ),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.REVIEW",
                route = "review",
                title = "Spaced Review",
                description = "Spaced-repetition review of previously completed lessons",
                icon = "🔁",
                tags = listOf("review", "spaced-repetition", "flashcard", "memory"),
                sourceFile = "feature/feature-review/src/main/kotlin/com/ethicalhacking/feature/review/ReviewScreen.kt",
                previewProvider = "ReviewScreenPreview",
                version = 1,
            ),

            // ── Developer-only screens ─────────────────────────────────────────

            ScreenEntry(
                id = "SCREEN.DEVELOPER",
                route = "debug_lab/developer",
                title = "Developer Tools",
                description = "Registry browser, platform inspector, search engine test, SSH debug tools",
                icon = "🛠️",
                tags = listOf("developer", "debug", "registry", "inspector", "ssh", "platform"),
                sourceFile = "feature/feature-debuglab/src/main/kotlin/com/ethicalhacking/feature/debuglab/DeveloperScreen.kt",
                isDevOnly = true,
                previewProvider = "DeveloperScreenPreview",
                components = listOf("DEV.REGISTRY_PANEL", "DEV.SEARCH", "DEV.TREE"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.CONNECTION_DEBUG",
                route = "connection_debug",
                title = "Connection Debug",
                description = "SSH connection diagnostics — host, port, latency, auth state",
                icon = "🔌",
                tags = listOf("debug", "ssh", "connection", "terminal", "diagnostics"),
                sourceFile = "feature/feature-terminal/src/main/kotlin/com/ethicalhacking/feature/terminal/ConnectionDebugScreen.kt",
                isDevOnly = true,
                previewProvider = "ConnectionDebugScreenPreview",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.GDPR",
                route = "gdpr",
                title = "Privacy Controls",
                description = "GDPR/CCPA data rights — export my data, delete my account (NOTE: built but not yet wired into AppNavGraph)",
                icon = "🛡️",
                tags = listOf("gdpr", "privacy", "legal", "export", "delete"),
                sourceFile = "feature/feature-legal/src/main/kotlin/com/ethicalhacking/feature/legal/GdprScreen.kt",
                components = listOf("GDPR.DIALOG.DELETE_ACCOUNT"),
                navigatesTo = listOf("GDPR.DIALOG.DELETE_ACCOUNT"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.TERMINAL_PROFILE",
                route = "terminal_profiles",
                title = "SSH Profiles",
                description = "Saved SSH connection profiles — activate, edit, delete; add via FAB (NOTE: built but not yet wired into AppNavGraph)",
                icon = "🗂️",
                tags = listOf("ssh", "profiles", "terminal", "connections"),
                sourceFile = "feature/feature-terminal/src/main/kotlin/com/ethicalhacking/feature/terminal/TerminalProfileScreen.kt",
                components = listOf("TERMINAL_PROFILE.DIALOG.DELETE"),
                navigatesTo = listOf("TERMINAL_PROFILE.DIALOG.DELETE"),
                version = 1,
            ),

            // ── Engagement & content screens (registered in the full-flow sweep) ──

            ScreenEntry(
                id = "SCREEN.ONBOARDING",
                route = "onboarding",
                title = "Onboarding",
                description = "First-run pager: welcome pages + daily-goal picker, ends at the placement test",
                icon = "👋",
                tags = listOf("onboarding", "first-run", "goal", "pager"),
                sourceFile = "feature/feature-onboarding/src/main/kotlin/com/ethicalhacking/feature/onboarding/OnboardingScreen.kt",
                navigatesTo = listOf("SCREEN.PLACEMENT", "SCREEN.ONBOARDING.GOAL_PICKER"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.PLACEMENT",
                route = "placement",
                title = "Placement Test",
                description = "10-question skill placement quiz — progress bar, topic chips, A–D options; score maps to a suggested starting course (0–3 pentest, 4–6 network, 7–10 advanced)",
                icon = "📝",
                tags = listOf("placement", "quiz", "onboarding", "skill"),
                sourceFile = "feature/feature-onboarding/src/main/kotlin/com/ethicalhacking/feature/onboarding/PlacementScreen.kt",
                navigatesTo = listOf("SCREEN.HOME", "SCREEN.PLACEMENT.STATE.RESULT"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.LEADERBOARD",
                route = "leaderboard",
                title = "Leaderboard",
                description = "Top hackers ranked by XP — rank, badge, level; current user highlighted",
                icon = "🏅",
                tags = listOf("leaderboard", "xp", "rank", "social"),
                sourceFile = "feature/feature-leaderboard/src/main/kotlin/com/ethicalhacking/feature/leaderboard/LeaderboardScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.STATS",
                route = "stats",
                title = "Stats",
                description = "Study statistics — streak, total XP, lessons, hours, quizzes, average score",
                icon = "📊",
                tags = listOf("stats", "streak", "xp", "metrics"),
                sourceFile = "feature/feature-stats/src/main/kotlin/com/ethicalhacking/feature/stats/StatsScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.SHOP",
                route = "shop",
                title = "Shop",
                description = "XP shop — protection, boost, and cosmetic items bought with earned XP",
                icon = "🛒",
                tags = listOf("shop", "xp", "items", "boost"),
                sourceFile = "feature/feature-shop/src/main/kotlin/com/ethicalhacking/feature/shop/ShopScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.CHALLENGES",
                route = "challenges",
                title = "Challenges",
                description = "Daily and weekly challenges with XP rewards and reset timers",
                icon = "🎲",
                tags = listOf("challenges", "daily", "weekly", "xp"),
                sourceFile = "feature/feature-challenges/src/main/kotlin/com/ethicalhacking/feature/challenges/ChallengesScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.BOOKMARKS",
                route = "bookmarks",
                title = "Bookmarks",
                description = "Saved lessons — tap to jump back into the lesson, remove with one tap",
                icon = "🔖",
                tags = listOf("bookmarks", "saved", "lessons"),
                sourceFile = "feature/feature-bookmarks/src/main/kotlin/com/ethicalhacking/feature/bookmarks/BookmarksScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.ALL_NOTES",
                route = "notes/all",
                title = "All Notes",
                description = "Every note across all lessons and courses in one list",
                icon = "🗒️",
                tags = listOf("notes", "all", "list"),
                sourceFile = "feature/feature-notes/src/main/kotlin/com/ethicalhacking/feature/notes/AllNotesScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.NOTES",
                route = "notes/{courseId}/{lessonId}",
                title = "Lesson Notes",
                description = "Per-lesson notes — write, edit, delete; draft editor with save/update",
                icon = "✏️",
                tags = listOf("notes", "lesson", "editor"),
                sourceFile = "feature/feature-notes/src/main/kotlin/com/ethicalhacking/feature/notes/NotesScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.MISSION_DETAIL",
                route = "missions/{missionId}",
                title = "Mission Detail",
                description = "Single mission walkthrough — narrative step cards with progress, choice/quiz option buttons, ends at the XP-reveal state",
                icon = "🪂",
                tags = listOf("missions", "detail", "xp"),
                sourceFile = "feature/feature-missions/src/main/kotlin/com/ethicalhacking/feature/missions/MissionDetailScreen.kt",
                navigatesTo = listOf("SCREEN.MISSION_DETAIL.STATE.COMPLETE", "SCREEN.MISSIONS"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.DRILL",
                route = "drill/{courseId}",
                title = "Command Drill",
                description = "Speed-drill for terminal commands — hearts row, scenario card, monospace terminal input, Submit, correct/wrong feedback card with XP badge",
                icon = "⌨️",
                tags = listOf("drill", "commands", "practice", "terminal"),
                sourceFile = "feature/feature-drill/src/main/kotlin/com/ethicalhacking/feature/drill/DrillScreen.kt",
                navigatesTo = listOf("SCREEN.DRILL.STATE.FEEDBACK"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.CERTIFICATE",
                route = "certificate/{courseId}/{courseTitle}",
                title = "Certificate",
                description = "Course-completion certificate — user name, course, lessons, study time, date",
                icon = "🏆",
                tags = listOf("certificate", "completion", "course"),
                sourceFile = "feature/feature-certificates/src/main/kotlin/com/ethicalhacking/feature/certificates/CertificateScreen.kt",
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.TERMUX_SETUP",
                route = "termux_setup",
                title = "Termux SSH Setup",
                description = "9-step guided lesson: install Termux + OpenSSH, configure, start server, connect, verify, practice",
                icon = "🛠️",
                tags = listOf("termux", "ssh", "setup", "lesson", "guided"),
                sourceFile = "feature/feature-terminal/src/main/kotlin/com/ethicalhacking/feature/terminal/TermuxSetupLesson.kt",
                navigatesTo = listOf("SCREEN.HOME"),
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.TERMINAL_DEBUG",
                route = "terminal_debug",
                title = "Terminal Debug",
                description = "Live SSH session state, last command + output, and an arbitrary-command runner",
                icon = "🖥️",
                tags = listOf("debug", "terminal", "ssh", "commands"),
                sourceFile = "feature/feature-terminal/src/main/kotlin/com/ethicalhacking/feature/terminal/TerminalDebugScreen.kt",
                isDevOnly = true,
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.SESSION_DEBUG",
                route = "session_debug",
                title = "Session Debug",
                description = "SSH session lifecycle — status, uptime, persistence indicators, disconnect controls",
                icon = "🔗",
                tags = listOf("debug", "session", "ssh", "lifecycle"),
                sourceFile = "feature/feature-terminal/src/main/kotlin/com/ethicalhacking/feature/terminal/SessionDebugScreen.kt",
                isDevOnly = true,
                version = 1,
            ),

            ScreenEntry(
                id = "SCREEN.VERIFICATION_DEBUG",
                route = "verification_debug",
                title = "Verification Debug",
                description = "ConnectionVerificationEngine milestones, current report, re-run and reset controls",
                icon = "✅",
                tags = listOf("debug", "verification", "milestones", "ssh"),
                sourceFile = "feature/feature-terminal/src/main/kotlin/com/ethicalhacking/feature/terminal/VerificationDebugScreen.kt",
                isDevOnly = true,
                version = 1,
            ),
        )
    }
}
