package com.ethicalhacking.feature.home.capture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.feature.home.CourseSwitcherSheetContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the course-switcher sheet (zigzag course path) for the portal.
 *
 * This lives in its OWN class with a TALL window (h1600dp) because the sheet
 * holds the full course catalogue (11 cards). The default home capture window
 * (h800dp) would clip the lower cards, and a clipped card has no pixels → it
 * would fall back to the HTML mock. Here the whole path renders unclipped, so
 * every SHEET.CARD.<COURSE> node gets its real Compose screenshot, and each
 * card's Modifier.opensId("COURSE.<COURSE>") wires it into the course tree.
 *
 * Run via: ./gradlew :feature:feature-home:recordRoborazziDebug
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h1600dp-xxhdpi")
class CourseSwitcherSheetCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private class SampleCourse(
        override val id: String, override val title: String, override val icon: String,
        override val color: Long,
    ) : CourseEntry {
        override val subtitle = ""
        override val route = id
        override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {}
    }

    @Test
    fun captureCourseSwitcherSheet() {
        // The REAL course catalogue — each card's id drives stableId
        // SHEET.CARD.<ID> and an opensId edge to the canonical COURSE.<ID> node.
        // Ids/colours mirror the feature *Entry classes (PentestEntry, ReconEntry…).
        val courses = listOf(
            SampleCourse("pentest", "Penetration Testing", "🎯", 0xFF00FF88),
            SampleCourse("recon", "Reconnaissance & OSINT", "🔍", 0xFF00B4D8),
            SampleCourse("network", "Network Security", "🌐", 0xFF4D79FF),
            SampleCourse("webapp", "Web App Security", "🕷", 0xFFFF9F43),
            SampleCourse("wireless", "Wireless Security", "📡", 0xFFBD93F9),
            SampleCourse("redteam", "Red Teaming", "🔴", 0xFFFF4D4D),
            SampleCourse("forensics", "Digital Forensics", "🔬", 0xFF1DE9B6),
            SampleCourse("malware", "Malware Analysis", "🦠", 0xFFFF79C6),
            SampleCourse("crypto", "Cryptography", "🔐", 0xFFFFD700),
            SampleCourse("social", "Social Engineering", "🎭", 0xFFCCD6F6),
            SampleCourse("debug_lab", "Terminal Debug Lab", "🔧", 0xFF00FF88),
        )
        val progress = mapOf(
            "pentest" to 0.64f, "recon" to 0.21f, "crypto" to 0.08f,
            "network" to 0f, "webapp" to 0f, "wireless" to 0f,
        )
        rule.setContent {
            EthicalHackingTheme {
                // same backdrop the ModalBottomSheet gives it in the real APK
                Box(Modifier.background(Color(0xFF111827))) {
                    CourseSwitcherSheetContent(
                        courses = courses, activeCourseId = "pentest",
                        onSelect = {}, progressById = progress,
                        contentMaxHeight = 1500.dp,
                    )
                }
            }
        }
        LayoutCapture.capture(rule)
    }
}
