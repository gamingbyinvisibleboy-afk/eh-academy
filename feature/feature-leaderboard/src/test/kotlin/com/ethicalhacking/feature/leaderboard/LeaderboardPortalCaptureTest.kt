package com.ethicalhacking.feature.leaderboard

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
 * Captures the REAL Compose layout of the Leaderboard (SCREEN.LEADERBOARD) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class LeaderboardPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val sample = listOf(
        LeaderboardEntry(1, "Ghost_Root", 9800, 14, "👑"),
        LeaderboardEntry(2, "ZeroDay_Zoe", 8750, 13, "🥈"),
        LeaderboardEntry(3, "PacketStorm", 7200, 12, "🥉"),
        LeaderboardEntry(4, "You", 5100, 9, "🎯", isCurrentUser = true),
        LeaderboardEntry(5, "NullByte", 4800, 9, "🔰"),
    )

    @Test
    fun captureLeaderboard() {
        rule.setContent { EthicalHackingTheme {
            LeaderboardScreenContent(entries = sample, onBack = {})
        } }
        LayoutCapture.capture(rule)
    }
}
