package com.ethicalhacking.feature.achievements

import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class AchievementsPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureAchievements() {
        rule.setContent {
            EthicalHackingTheme {
                AchievementsScreenContent(state = AchievementsState(), onBack = {})
            }
        }
        LayoutCapture.capture(rule)
    }
}
