package com.ethicalhacking.feature.debuglab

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
class DebugLabPortalCaptureTest {
    @get:Rule val rule = createComposeRule()
    @Test fun capture() {
        // Mark the first module's opening lessons done so the captured hexagon
        // snake shows the glowing completed trail + a CURRENT node, not all-locked.
        val firstModule = DEBUG_MODULES.firstOrNull()
        val done = firstModule?.lessons?.take(2)?.map { it.id }?.toSet() ?: emptySet()
        rule.setContent { EthicalHackingTheme {
            DebugLabScreenContent(state = DebugLabState(completedLessons = done), onBack = {}, onLessonClick = {},
                onDeveloperToolsClick = {}, onReset = {})
        } }
        LayoutCapture.capture(rule)
    }

    @Test fun captureResetProgressDialog() {
        rule.setContent { EthicalHackingTheme {
            ResetProgressDialogContent(onConfirm = {}, onCancel = {})
        } }
        LayoutCapture.capture(rule)
    }
}
