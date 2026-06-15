package com.ethicalhacking.feature.legal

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
 * Captures the REAL Compose layout of the GDPR privacy screen (SCREEN.GDPR)
 * and its delete-account confirmation dialog (GDPR.DIALOG.DELETE_ACCOUNT).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class GdprPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureGdprScreen() {
        rule.setContent {
            EthicalHackingTheme {
                GdprScreenContent(
                    state = GdprState.Idle,
                    onBack = {}, onExport = {}, onDeleteConfirmed = {},
                )
            }
        }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureDeleteAccountDialog() {
        rule.setContent {
            EthicalHackingTheme {
                DeleteAccountDialogContent(onConfirm = {}, onCancel = {})
            }
        }
        LayoutCapture.capture(rule)
    }
}
