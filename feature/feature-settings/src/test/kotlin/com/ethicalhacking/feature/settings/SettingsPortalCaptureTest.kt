package com.ethicalhacking.feature.settings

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
 * Captures the REAL Compose layout of the Settings screen (SCREEN.SETTINGS) and
 * its entire element subtree. One tag on the screen root → the whole tree.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class SettingsPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureSettings() {
        rule.setContent {
            EthicalHackingTheme {
                SettingsScreenContent(
                    state = SettingsState(),
                    onBack = {}, onNavigateToProfile = {},
                    onTermuxSetupClick = {}, onConnectionDebugClick = {},
                    onTerminalDebugClick = {}, onSessionDebugClick = {},
                    onVerificationDebugClick = {},
                    onSetShowProgress = {}, onSetAutoComplete = {},
                    onSetNotifications = {}, onSetDarkMode = {},
                    onClearProgress = {},
                )
            }
        }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureClearProgressDialog() {
        rule.setContent {
            EthicalHackingTheme {
                ClearProgressDialogContent(onConfirm = {}, onCancel = {})
            }
        }
        LayoutCapture.capture(rule)
    }
}
