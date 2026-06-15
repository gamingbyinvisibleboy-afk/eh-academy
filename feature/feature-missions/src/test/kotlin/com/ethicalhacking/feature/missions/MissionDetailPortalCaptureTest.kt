package com.ethicalhacking.feature.missions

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
 * Captures the REAL Compose layout of the Mission Detail screen
 * (SCREEN.MISSION_DETAIL, a narrative step) and its XP-reveal end state
 * (SCREEN.MISSION_DETAIL.STATE.COMPLETE) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class MissionDetailPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureMissionDetail() {
        rule.setContent { EthicalHackingTheme {
            MissionDetailScreenContent(
                state = MissionsState(activeMission = SAMPLE_MISSION, currentStep = 1),
                onChoice = {}, onComplete = {}, onBack = {},
            )
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureMissionComplete() {
        rule.setContent { EthicalHackingTheme {
            MissionDetailScreenContent(
                state = MissionsState(
                    activeMission = SAMPLE_MISSION,
                    currentStep = SAMPLE_MISSION.steps.size,
                    completed = true,
                    xpEarned = SAMPLE_MISSION.xpReward,
                ),
                onChoice = {}, onComplete = {}, onBack = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
