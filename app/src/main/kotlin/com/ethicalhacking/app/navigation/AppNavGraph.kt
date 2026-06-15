package com.ethicalhacking.app.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.feature.achievements.AchievementsScreen
import com.ethicalhacking.feature.bookmarks.BookmarksScreen
import com.ethicalhacking.feature.certificates.CertificateScreen
import com.ethicalhacking.feature.challenges.ChallengesScreen
import com.ethicalhacking.feature.legal.PrivacyPolicyScreen
import com.ethicalhacking.feature.legal.TermsOfServiceScreen
import com.ethicalhacking.feature.legal.GdprScreen
import com.ethicalhacking.feature.legal.AgeVerificationScreen
import com.ethicalhacking.feature.drill.DrillScreen
import com.ethicalhacking.feature.home.HomeScreen
import com.ethicalhacking.feature.leaderboard.LeaderboardScreen
import com.ethicalhacking.feature.lesson.engine.LessonRegistry
import com.ethicalhacking.feature.lesson.ui.LessonEngineScreen
import com.ethicalhacking.feature.missions.MissionsScreen
import com.ethicalhacking.feature.missions.MissionDetailScreen
import com.ethicalhacking.feature.notes.AllNotesScreen
import com.ethicalhacking.feature.onboarding.OnboardingScreen
import com.ethicalhacking.feature.onboarding.PlacementScreen
import com.ethicalhacking.feature.path.PathScreen
import com.ethicalhacking.feature.profile.ProfileScreen
import com.ethicalhacking.feature.review.ReviewScreen
import com.ethicalhacking.feature.search.SearchScreen
import com.ethicalhacking.feature.settings.SettingsScreen
import com.ethicalhacking.feature.shop.ShopScreen
import com.ethicalhacking.feature.stats.StatsScreen
import com.ethicalhacking.feature.pentest.PentestEntry
import com.ethicalhacking.feature.recon.ReconEntry
import com.ethicalhacking.feature.network.NetworkEntry
import com.ethicalhacking.feature.webapp.WebappEntry
import com.ethicalhacking.feature.wireless.WirelessEntry
import com.ethicalhacking.feature.redteam.RedteamEntry
import com.ethicalhacking.feature.forensics.ForensicsEntry
import com.ethicalhacking.feature.malware.MalwareEntry
import com.ethicalhacking.feature.crypto.CryptoEntry
import com.ethicalhacking.feature.social.SocialEntry
import com.ethicalhacking.feature.debuglab.DebugLabEntry
import com.ethicalhacking.feature.terminal.ConnectionDebugScreen
import com.ethicalhacking.feature.terminal.SessionDebugScreen
import com.ethicalhacking.feature.terminal.TerminalDebugScreen
import com.ethicalhacking.feature.terminal.TermuxSetupLesson
import com.ethicalhacking.feature.terminal.VerificationDebugScreen

// ── Route constants ────────────────────────────────────────────────────────
object Routes {
    // Core
    const val HOME          = "home"
    const val ONBOARDING    = "onboarding"
    const val PLACEMENT     = "placement"
    // Learning
    const val PATH          = "path"
    const val MISSIONS      = "missions"
    const val REVIEW        = "review"
    const val CHALLENGES    = "challenges"
    // Profile & social
    const val PROFILE       = "profile"
    const val ACHIEVEMENTS  = "achievements"
    const val LEADERBOARD   = "leaderboard"
    const val STATS         = "stats"
    const val SHOP          = "shop"
    // Utility
    const val SEARCH        = "search"
    const val ALL_NOTES     = "notes/all"
    const val BOOKMARKS     = "bookmarks"
    const val SETTINGS      = "settings"
    const val TERMUX_SETUP      = "termux_setup"
    const val CONNECTION_DEBUG    = "connection_debug"
    const val TERMINAL_DEBUG      = "terminal_debug"
    const val SESSION_DEBUG       = "session_debug"
    const val VERIFICATION_DEBUG  = "verification_debug"
    // Dynamic
    /** Generic "open any registered lesson by id" — the one route every course uses.
     *  Carries courseId too: LessonEngineViewModel reads both from SavedStateHandle. */
    const val LESSON_PATTERN = "lesson/{courseId}/{lessonId}"
    fun lesson(courseId: String, lessonId: String) = "lesson/$courseId/$lessonId"
    fun certificate(courseId: String, courseTitle: String) = "certificate/$courseId/$courseTitle"
    fun notes(courseId: String, lessonId: String) = "notes/$courseId/$lessonId"
    fun drill(courseId: String) = "drill/$courseId"
    fun missionDetail(missionId: String) = "missions/$missionId"
}

// ── All course entries (source of truth) ──────────────────────────────────
val courseEntries: List<CourseEntry> = listOf(
    DebugLabEntry(),       // debug course — validates SSH, commands, session (remove before production)
    PentestEntry(),
    ReconEntry(),
    NetworkEntry(),
    WebappEntry(),
    WirelessEntry(),
    RedteamEntry(),
    ForensicsEntry(),
    MalwareEntry(),
    CryptoEntry(),
    SocialEntry(),
)

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { slideInHorizontally { it / 2 } + fadeIn() },
        exitTransition = { slideOutHorizontally { -it / 2 } + fadeOut() },
        popEnterTransition = { slideInHorizontally { -it / 2 } + fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 2 } + fadeOut() },
    ) {

        // ── Home dashboard ─────────────────────────────────────────────
        composable(Routes.HOME) {
            HomeScreen(
                courses = courseEntries,
                onCourseSelected = { course -> navController.navigate(course.route) },
                onSearchClick = { navController.navigate(Routes.SEARCH) },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onLeaderboardClick = { navController.navigate(Routes.LEADERBOARD) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onBookmarksClick = { navController.navigate(Routes.BOOKMARKS) },
                onNotesClick = { navController.navigate(Routes.ALL_NOTES) },
                onTermuxSetupClick = { navController.navigate(Routes.TERMUX_SETUP) },
                onOpenLesson = { courseId, lessonId -> navController.navigate(Routes.lesson(courseId, lessonId)) },
                authoredLessonIds = LessonRegistry.all.map { it.id }.toSet(),
            )
        }

        // ── Course screens (each CourseEntry registers its own route) ──
        courseEntries.forEach { course ->
            course.registerRoutes(this, navController)
        }

        // ── Generic lesson route — open ANY registered lesson by id ────
        // The single entry point every course/screen uses to launch an engine
        // lesson. Resolves from LessonRegistry, so data lessons (assets/server)
        // and Kotlin lessons are reachable identically. No per-course route.
        composable(
            route = Routes.LESSON_PATTERN,
            arguments = listOf(
                navArgument("courseId") { type = NavType.StringType },
                navArgument("lessonId") { type = NavType.StringType },
            ),
        ) { back ->
            val courseId = back.arguments?.getString("courseId") ?: ""
            val lessonId = back.arguments?.getString("lessonId")
            val lesson = lessonId?.let { LessonRegistry.findById(it) } ?: return@composable
            // Next lesson = the following one in the same course (registry order).
            val courseLessons = LessonRegistry.findByCourse(lesson.metadata.courseId)
            val idx = courseLessons.indexOfFirst { it.id == lesson.id }
            val next = courseLessons.getOrNull(idx + 1)
            LessonEngineScreen(
                lesson = lesson,
                onBack = { navController.popBackStack() },
                onNext = next?.let { n -> { navController.navigate(Routes.lesson(courseId, n.id)) {
                    popUpTo(Routes.LESSON_PATTERN) { inclusive = true }
                } } },
            )
        }

        // ── Platform features ──────────────────────────────────────────
        composable(Routes.PROFILE) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.LEADERBOARD) {
            LeaderboardScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLesson = { courseId, topicId, _ ->
                    val course = courseEntries.firstOrNull { it.id == courseId }
                    if (course != null) navController.navigate(course.route)
                },
            )
        }

        composable(Routes.ALL_NOTES) {
            AllNotesScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.BOOKMARKS) {
            BookmarksScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLesson = { courseId, _ ->
                    val course = courseEntries.firstOrNull { it.id == courseId }
                    if (course != null) navController.navigate(course.route)
                },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onTermuxSetupClick = { navController.navigate(Routes.TERMUX_SETUP) },
                onConnectionDebugClick = { navController.navigate(Routes.CONNECTION_DEBUG) },
                onTerminalDebugClick = { navController.navigate(Routes.TERMINAL_DEBUG) },
                onSessionDebugClick = { navController.navigate(Routes.SESSION_DEBUG) },
                onVerificationDebugClick = { navController.navigate(Routes.VERIFICATION_DEBUG) },
            )
        }

        composable(Routes.CONNECTION_DEBUG) {
            ConnectionDebugScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.TERMINAL_DEBUG) {
            TerminalDebugScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.SESSION_DEBUG) {
            SessionDebugScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.VERIFICATION_DEBUG) {
            VerificationDebugScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.TERMUX_SETUP) {
            TermuxSetupLesson(
                onBack = { navController.popBackStack() },
                onComplete = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.TERMUX_SETUP) { inclusive = true }
                    }
                },
            )
        }

        // ── Duolingo-style engagement screens ─────────────────────────
        composable(Routes.ONBOARDING) {
            OnboardingScreen(onFinished = {
                navController.navigate(Routes.PLACEMENT) {
                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                }
            })
        }

        composable(Routes.PLACEMENT) {
            PlacementScreen(onComplete = { startCourse ->
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.PLACEMENT) { inclusive = true }
                }
            })
        }

        composable(Routes.PATH) {
            PathScreen(
                courses = courseEntries,
                onCourseClick = { course -> navController.navigate(course.route) },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
            )
        }

        composable(Routes.MISSIONS) {
            MissionsScreen(
                onBack = { navController.popBackStack() },
                onMissionStart = { mission -> navController.navigate(Routes.missionDetail(mission.id)) },
            )
        }

        composable(
            route = "missions/{missionId}",
            arguments = listOf(navArgument("missionId") { type = NavType.StringType }),
        ) { backStack ->
            MissionDetailScreen(
                missionId = backStack.arguments?.getString("missionId") ?: "",
                onBack = { navController.popBackStack() },
                onComplete = { navController.popBackStack() },
            )
        }

        composable(Routes.REVIEW) {
            ReviewScreen(
                onBack = { navController.popBackStack() },
                onComplete = { navController.popBackStack() },
            )
        }

        composable(Routes.CHALLENGES) {
            ChallengesScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.ACHIEVEMENTS) {
            AchievementsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.SHOP) {
            ShopScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.STATS) {
            StatsScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = "drill/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.StringType }),
        ) { backStack ->
            DrillScreen(
                courseId = backStack.arguments?.getString("courseId") ?: "",
                onBack = { navController.popBackStack() },
                onComplete = { navController.popBackStack() },
            )
        }

        composable(
            route = "certificate/{courseId}/{courseTitle}",
            arguments = listOf(
                navArgument("courseId") { type = NavType.StringType },
                navArgument("courseTitle") { type = NavType.StringType },
            ),
        ) {
            CertificateScreen(onBack = { navController.popBackStack() })
        }
    }
}
