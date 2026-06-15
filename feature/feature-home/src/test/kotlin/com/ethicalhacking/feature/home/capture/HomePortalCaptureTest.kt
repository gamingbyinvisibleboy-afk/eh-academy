package com.ethicalhacking.feature.home.capture

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.components.CourseCard
import com.ethicalhacking.core.ui.components.HexLessonItem
import com.ethicalhacking.core.ui.components.HexModuleItem
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.feature.home.CourseSwitcherSheetContent
import com.ethicalhacking.feature.home.HomeTopBar
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the REAL tagged composables and captures their true Compose layout
 * (PNG + bounds) for the portal. Phase-0 slice: Home top bar + course card.
 *
 * Run via: ./gradlew :feature:feature-home:recordRoborazziDebug
 * Output:  feature/feature-home/build/outputs/roborazzi/compose/{previews,layout}/
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class HomePortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val bg = Color(0xFF0A0E1A)

    @Test
    fun captureHomeTopBar() {
        rule.setContent {
            EthicalHackingTheme {
                HomeTopBar(
                    courseIcon = "🎯",
                    courseAccent = Color(0xFF00FF88),
                    connState = GlobalConnectionState(),
                    onSwitcherClick = {},
                    onConnectionClick = {},
                    onSearchClick = {},
                    onSettingsClick = {},
                )
            }
        }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureCourseCard() {
        rule.setContent {
            EthicalHackingTheme {
                Box(Modifier.background(bg).padding(16.dp)) {
                    CourseCard(
                        icon = "🎯",
                        title = "Penetration Testing",
                        subtitle = "Master ethical hacking",
                        accentColor = Color(0xFF00FF88),
                        progress = 0.45f,
                        lessonsTotal = 32,
                        lessonsCompleted = 14,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        LayoutCapture.capture(rule)
    }

    // NOTE: the course-switcher sheet is captured in CourseSwitcherSheetCaptureTest
    // (its own class with a TALL window so all 11 course cards render unclipped).

    // Tall window so the WHOLE sample path composes (a LazyColumn skips off-screen
    // items) → every module + lesson hexagon renders and gets its own real-name
    // screenshot, instead of only the first module fitting an 800dp frame.
    @Config(sdk = [35], qualifiers = "w360dp-h1700dp-xxhdpi")
    @Test
    fun captureHomeScreen() {
        // Sample of the active course's hex path so SCREEN.HOME captures the real
        // lesson snake + the current-module section card.
        val modules = listOf(
            HexModuleItem(
                id = "linux_basics",
                title = "Linux Basics",
                lessons = listOf(
                    HexLessonItem("l1", "The Shell", "read", 8),
                    HexLessonItem("l2", "Navigation", "lab", 12),
                ),
            ),
            HexModuleItem(
                id = "files_dirs",
                title = "Files & Directories",
                lessons = listOf(
                    HexLessonItem("l3", "Listing Files", "read", 6),
                    HexLessonItem("l4", "Permissions Lab", "lab", 15),
                    HexLessonItem("l5", "Module Quiz", "quiz", 10),
                ),
            ),
        )
        rule.setContent {
            EthicalHackingTheme {
                com.ethicalhacking.feature.home.HomeScreenContent(
                    courseIcon = "🎯",
                    courseAccent = Color(0xFF00FF88),
                    connState = GlobalConnectionState(),
                    cardTitle = "Files & Directories",
                    cardSubtitle = "MODULE 2 · 1/3 lessons",
                    modules = modules,
                    completedLessons = setOf("l1", "l2", "l3"),
                    currentLessonId = "l4",
                    onSwitcherClick = {}, onConnectionClick = {},
                    onSearchClick = {}, onSettingsClick = {},
                    onCardJump = {}, onCardNotes = {}, onLessonClick = {},
                )
            }
        }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureSectionCard() {
        // The single, portal-tagged HOME.SECTION_CARD lives on the home screen
        // below the top bar; it reflects the ACTIVE course and updates on switch.
        rule.setContent {
            EthicalHackingTheme {
                Box(Modifier.background(bg).padding(16.dp)) {
                    com.ethicalhacking.core.ui.components.SectionCard(
                        title = "Penetration Testing",
                        subtitle = "3/35 lessons · 8% complete",
                        accentColor = Color(0xFF00FF88),
                        onJump = {},
                        onOpenNotes = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .stableId("HOME.SECTION_CARD"),
                        jumpModifier = Modifier
                            .stableId("HOME.SECTION_CARD.JUMP")
                            .opensId("HOME.SECTION_CARD"),
                        guidebookModifier = Modifier
                            .stableId("HOME.SECTION_CARD.GUIDEBOOK")
                            .opensId("SCREEN.NOTES"),
                    )
                }
            }
        }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureUnlockDialog() {
        rule.setContent {
            EthicalHackingTheme {
                com.ethicalhacking.core.billing.ui.UnlockDialogContent(
                    courseTitle = "Penetration Testing",
                    priceDisplay = "$9.99",
                    onConfirm = {}, onDismiss = {},
                )
            }
        }
        LayoutCapture.capture(rule)
    }
}
