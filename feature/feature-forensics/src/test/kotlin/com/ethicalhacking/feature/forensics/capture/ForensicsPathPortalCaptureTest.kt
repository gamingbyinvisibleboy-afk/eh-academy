package com.ethicalhacking.feature.forensics.capture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.common.repository.CourseLoader
import com.ethicalhacking.core.ui.components.HexLessonItem
import com.ethicalhacking.core.ui.components.HexModuleItem
import com.ethicalhacking.core.ui.components.hexLessonPath
import com.ethicalhacking.core.ui.semantics.stableId
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the REAL hex lesson path for this course so COURSE.FORENSICS and its
 * modules/lessons show the true Compose design (not the HTML mock). The path is
 * tagged with idPrefix "COURSE.FORENSICS" so each module/lesson's captured ID matches its
 * registry ID (COURSE.X.MODULE/.LESSON) and flips from mock to REAL with its own
 * screenshot. Real curriculum is loaded from the shipped course JSON.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h6900dp-hdpi")
class ForensicsPathPortalCaptureTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureCoursePath() {
        val ctx = RuntimeEnvironment.getApplication()
        val course = CourseLoader.load(ctx, "forensics_course.json")
        val modules = course.topics.map { t ->
            HexModuleItem(
                id = t.id,
                title = t.title,
                lessons = t.lessons.map { HexLessonItem(it.id, it.title, it.type, it.durationMin) },
            )
        }
        val current = modules.firstOrNull()?.lessons?.firstOrNull()?.id
        rule.setContent {
            EthicalHackingTheme {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0A0E1A))
                        .stableId("COURSE.FORENSICS"),
                ) {
                    hexLessonPath(
                        modules = modules,
                        completedLessons = emptySet(),
                        currentLessonId = current,
                        accent = Color(0xFF1DE9B6L),
                        onLessonClick = {},
                        idPrefix = "COURSE.FORENSICS",
                    )
                }
            }
        }
        LayoutCapture.capture(rule)
    }
}
