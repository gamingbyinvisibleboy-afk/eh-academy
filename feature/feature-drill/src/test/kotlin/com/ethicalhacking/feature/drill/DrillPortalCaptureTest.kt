package com.ethicalhacking.feature.drill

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
 * Captures the REAL Compose layout of the Command Drill screen (SCREEN.DRILL,
 * awaiting input — hearts row, scenario, terminal input, Submit) and its
 * answered state (SCREEN.DRILL.STATE.FEEDBACK — correct feedback card with
 * explanation + XP badge) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class DrillPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureDrill() {
        rule.setContent { EthicalHackingTheme {
            DrillScreenContent(
                session = DrillSession(SAMPLE_DRILLS),
                input = "nmap -sS -p- 10.0.0.1",
                feedback = null,
                onInputChange = {}, onSubmit = {}, onNext = {}, onBack = {},
            )
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureDrillFeedback() {
        val drill = SAMPLE_DRILLS.first()
        rule.setContent { EthicalHackingTheme {
            DrillScreenContent(
                session = DrillSession(SAMPLE_DRILLS, heartsLeft = 4),
                input = drill.answer,
                feedback = DrillResult(drill.id, drill.answer, correct = true, xpEarned = drill.xpReward),
                onInputChange = {}, onSubmit = {}, onNext = {}, onBack = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
