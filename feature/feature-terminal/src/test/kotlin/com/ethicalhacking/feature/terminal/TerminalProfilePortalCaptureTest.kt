package com.ethicalhacking.feature.terminal

import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.SshAuthMethod
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the REAL Compose layout of the SSH profiles screen
 * (SCREEN.TERMINAL_PROFILE) and its delete-profile confirmation dialog
 * (TERMINAL_PROFILE.DIALOG.DELETE).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class TerminalProfilePortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val profiles = listOf(
        ConnectionConfig.Ssh(
            id = "p1", name = "Termux (this phone)",
            host = "127.0.0.1", port = 8022, username = "u0_a123",
            authMethod = SshAuthMethod.Password("password"),
        ),
        ConnectionConfig.Ssh(
            id = "p2", name = "Lab VPS",
            host = "192.168.1.100", port = 22, username = "root",
            authMethod = SshAuthMethod.Password("password"),
        ),
    )

    @Test
    fun captureProfilesScreen() {
        rule.setContent {
            EthicalHackingTheme {
                TerminalProfileScreenContent(
                    profiles = profiles,
                    activeId = "p1",
                    onBack = {}, onAddProfile = {}, onEditProfile = {},
                    onActivate = {}, onDelete = {},
                )
            }
        }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureDeleteProfileDialog() {
        rule.setContent {
            EthicalHackingTheme {
                DeleteProfileDialogContent(
                    profileName = "Termux (this phone)",
                    onConfirm = {}, onCancel = {},
                )
            }
        }
        LayoutCapture.capture(rule)
    }
}
