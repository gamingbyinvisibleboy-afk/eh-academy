package com.ethicalhacking.feature.debuglab

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.feature.debuglab.developer.DeveloperToolsScreen
import com.ethicalhacking.feature.debuglab.developer.PlatformSearchScreen
import com.ethicalhacking.feature.debuglab.developer.PlatformTreeScreen
import com.ethicalhacking.feature.lesson.PracticeLessonScreen
import com.ethicalhacking.feature.lesson.ui.LessonEngineScreen

class DebugLabEntry : CourseEntry {
    override val id       = "debug_lab"
    override val title    = "Terminal Debug Lab"
    override val subtitle = "Validate SSH, commands & platform"
    override val icon     = "🔧"
    override val route    = "course/debug_lab"
    override val color    = 0xFF00FF88L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        // Course overview
        builder.composable(route) {
            DebugLabScreen(
                onBack = { nav.popBackStack() },
                onLessonClick = { lessonId ->
                    if (NEW_LESSONS.any { it.id == lessonId }) {
                        nav.navigate("debug_lab/new_lesson/$DEBUG_COURSE_ID/$lessonId")
                    } else {
                        nav.navigate("debug_lab/lesson/$DEBUG_COURSE_ID/$lessonId")
                    }
                },
                onDeveloperToolsClick = { nav.navigate("debug_lab/developer") },
            )
        }

        // ── Developer Tools ───────────────────────────────────────────────────

        builder.composable("debug_lab/developer") {
            DeveloperToolsScreen(
                onBack = { nav.popBackStack() },
                onOpenTree = { nav.navigate("debug_lab/platform_tree") },
                onOpenSearch = { nav.navigate("debug_lab/platform_search") },
            )
        }

        builder.composable("debug_lab/platform_tree") {
            PlatformTreeScreen(
                onBack = { nav.popBackStack() },
                onInspect = { /* open inspector panel — local state in screen */ },
            )
        }

        builder.composable("debug_lab/platform_search") {
            PlatformSearchScreen(
                onBack = { nav.popBackStack() },
                onInspect = { /* open inspector panel — local state in screen */ },
            )
        }

        // ── New block-engine lesson screen ────────────────────────────────────
        builder.composable(
            route = "debug_lab/new_lesson/{courseId}/{lessonId}",
            arguments = listOf(
                navArgument("courseId") { type = NavType.StringType },
                navArgument("lessonId") { type = NavType.StringType },
            ),
        ) { back ->
            val lessonId = back.arguments?.getString("lessonId") ?: return@composable
            val lesson = NEW_LESSONS.firstOrNull { it.id == lessonId } ?: return@composable

            val idx = NEW_LESSONS.indexOfFirst { it.id == lessonId }
            val nextLesson = if (idx < NEW_LESSONS.lastIndex) NEW_LESSONS[idx + 1] else null

            LessonEngineScreen(
                lesson = lesson,
                onBack = { nav.popBackStack() },
                onNext = nextLesson?.let { next ->
                    { nav.navigate("debug_lab/new_lesson/$DEBUG_COURSE_ID/${next.id}") {
                        popUpTo("debug_lab/new_lesson/{courseId}/{lessonId}") { inclusive = true }
                    } }
                },
            )
        }

        // ── Legacy lesson screen (PracticeLessonViewModel) ────────────────────
        builder.composable(
            route = "debug_lab/lesson/{courseId}/{lessonId}",
            arguments = listOf(
                navArgument("courseId") { type = NavType.StringType },
                navArgument("lessonId") { type = NavType.StringType },
            ),
        ) { back ->
            val lessonId = back.arguments?.getString("lessonId") ?: return@composable
            val lesson = DEBUG_LESSONS.firstOrNull { it.id == lessonId } ?: return@composable

            val idx = DEBUG_LESSONS.indexOfFirst { it.id == lessonId }
            val prevLesson = if (idx > 0) DEBUG_LESSONS[idx - 1] else null
            val nextLesson = if (idx < DEBUG_LESSONS.lastIndex) DEBUG_LESSONS[idx + 1] else null

            PracticeLessonScreen(
                lesson = lesson,
                onBack = { nav.popBackStack() },
                onPrevious = prevLesson?.let { prev ->
                    { nav.navigate("debug_lab/lesson/$DEBUG_COURSE_ID/${prev.id}") {
                        popUpTo("debug_lab/lesson/{courseId}/{lessonId}") { inclusive = true }
                    } }
                },
                onNext = nextLesson?.let { next ->
                    { nav.navigate("debug_lab/lesson/$DEBUG_COURSE_ID/${next.id}") {
                        popUpTo("debug_lab/lesson/{courseId}/{lessonId}") { inclusive = true }
                    } }
                },
            )
        }
    }
}
