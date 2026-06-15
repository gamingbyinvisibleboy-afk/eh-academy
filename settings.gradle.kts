pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "EthicalHackingCourse"

include(":app")

// ── Core infrastructure ────────────────────────────────────────────────────
include(":core:core-navigation")     // CourseEntry interface, nav contracts
include(":core:core-common")         // ProgressRepository, CourseLoader, models
include(":core:core-ui")             // Theme, shared Compose components
include(":core:core-capture")        // Portal layout-capture util (LayoutCapture) — shared by feature capture tests
include(":core:core-database")       // Room DB — notes, bookmarks, quiz results
include(":core:core-gamification")   // XP, streak, badges, level engine
include(":core:core-billing")        // Google Play Billing, CourseAccess (FREE/LOCKED/UNLOCKED)
include(":core:core-registry")       // Central CourseRegistry (single source of truth)
include(":core:core-analytics")      // Local study analytics — time spent, completion rate
include(":core:core-datastore")      // Centralized user preferences DataStore
include(":core:core-work")           // WorkManager workers — streak reminder, hearts, league reset
include(":core:core-network")        // HTTP client (Retrofit/OkHttp) for future online features
include(":core:core-testing")        // Shared test utilities — fakes, dispatchers, fixtures
include(":core:core-remote-config")  // Server-controlled feature flags + XP values + thresholds
include(":core:core-auth")           // Anonymous UUID + optional Google Sign-In + JWT

// ── Course content features ────────────────────────────────────────────────
include(":feature:feature-home")
include(":feature:feature-pentest")
include(":feature:feature-recon")
include(":feature:feature-network")
include(":feature:feature-webapp")
include(":feature:feature-wireless")
include(":feature:feature-redteam")
include(":feature:feature-forensics")
include(":feature:feature-malware")
include(":feature:feature-crypto")
include(":feature:feature-social")

// ── Platform features ──────────────────────────────────────────────────────
include(":feature:feature-quiz")          // Standalone MCQ engine with XP rewards
include(":feature:feature-profile")       // User profile — XP bar, badges, streak
include(":feature:feature-leaderboard")   // Top users by XP (local + optional remote)
include(":feature:feature-search")        // Full-text search across all 314 lessons
include(":feature:feature-notes")         // Per-lesson notes (Room DB)
include(":feature:feature-bookmarks")     // Bookmark lessons (Room DB)
include(":feature:feature-certificates")  // Completion certificates (HTML → shareable)
include(":feature:feature-settings")      // Theme toggle, font size, notifications

// ── Duolingo-style engagement features ────────────────────────────────────
include(":feature:feature-path")          // Visual skill tree — locked/unlocked course nodes
include(":feature:feature-drill")         // Command drill — type-the-command exercises
include(":feature:feature-missions")      // Scenario missions — narrative hacking challenges
include(":feature:feature-onboarding")   // First-run onboarding + placement test + goal picker
include(":feature:feature-review")        // Spaced repetition — resurface weak lessons
include(":feature:feature-achievements")  // Achievements gallery — earned/locked badge grid
include(":feature:feature-shop")          // Shop — spend XP on streak freezes, heart refills, boosts
include(":feature:feature-stats")         // Stats dashboard — heatmap, accuracy, XP over time
include(":feature:feature-challenges")    // Daily/weekly challenge system
include(":feature:feature-legal")          // Privacy policy, Terms, GDPR controls
include(":core:core-terminal")             // SSH/terminal infrastructure — connection factory, executor, history, validator
include(":core:core-lab")                  // Lab session models — LabSession, LabEnvironment, LabState, LabResult
include(":feature:feature-terminal")       // Terminal UI — panel, toolbar, output viewer, history, settings
include(":feature:feature-lesson")         // Lesson + terminal bridge — LessonCommand, LessonLab, LessonChallenge
include(":feature:feature-labs")           // Labs feature — LabScreen, LabViewModel, LabRepository
include(":feature:feature-debug-lab")      // Temporary debug course — validates SSH, commands, session, verification
