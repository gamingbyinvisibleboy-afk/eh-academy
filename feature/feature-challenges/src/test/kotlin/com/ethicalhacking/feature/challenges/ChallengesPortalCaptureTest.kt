package com.ethicalhacking.feature.challenges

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
 * Captures the REAL Compose layout of the Challenges screen (SCREEN.CHALLENGES) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class ChallengesPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val day = System.currentTimeMillis() + 86_400_000L
    private val sample = ChallengesState(
        daily = listOf(
            Challenge("d1", "Lesson Sprint", "Complete 3 lessons today", "🏃", Challenge.Type.DAILY, 3, 1, 50, day),
            Challenge("d2", "Quiz Ace", "Score 100% on any quiz", "🎯", Challenge.Type.DAILY, 1, 0, 30, day),
        ),
        weekly = listOf(
            Challenge("w1", "Course Crusher", "Finish 10 lessons this week", "📚", Challenge.Type.WEEKLY, 10, 4, 200, day * 7),
        ),
    )

    @Test
    fun captureChallenges() {
        rule.setContent { EthicalHackingTheme {
            ChallengesScreenContent(state = sample, onBack = {})
        } }
        LayoutCapture.capture(rule)
    }
}
