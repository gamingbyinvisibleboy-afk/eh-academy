package com.ethicalhacking.feature.stats

import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the REAL Compose layout of the Stats screen (SCREEN.STATS) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class StatsPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val sample = StatsState(
        totalXp = 1250, streakDays = 7, longestStreak = 12,
        totalLessons = 42, totalMinutes = 840, totalQuizzes = 18,
        averageQuizScore = 0.86f,
        courseAccuracy = listOf(
            CourseAccuracy("pentest", "Penetration Testing", 45, 50),
            CourseAccuracy("recon", "Reconnaissance", 30, 40),
        ),
        weeklyXp = listOf("W1" to 200, "W2" to 350, "W3" to 150, "W4" to 550),
    )

    @Test
    fun captureStats() {
        rule.setContent { EthicalHackingTheme {
            StatsScreenContent(state = sample, onBack = {})
        } }
        LayoutCapture.capture(rule)
    }
}
