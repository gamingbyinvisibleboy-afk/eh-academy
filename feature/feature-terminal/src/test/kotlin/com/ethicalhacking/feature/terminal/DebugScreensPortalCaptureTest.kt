package com.ethicalhacking.feature.terminal

import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.ConnectionVerificationEngine
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the REAL Compose layout of the terminal debug screens
 * (SCREEN.TERMINAL_DEBUG, SCREEN.SESSION_DEBUG, SCREEN.VERIFICATION_DEBUG)
 * and the Termux setup lesson (SCREEN.TERMUX_SETUP) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class DebugScreensPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val connected = GlobalConnectionState(
        status = ConnectionStatus.Connected(host = "127.0.0.1", username = "u0_a123"),
        uptimeMs = 754_000L,
    )

    @Test
    fun captureTerminalDebug() {
        rule.setContent { EthicalHackingTheme {
            TerminalDebugScreenContent(
                connState = connected,
                termState = TerminalDebugState(
                    lastCommand = "whoami",
                    lastOutput = "u0_a123",
                    lastDurationMs = 142,
                    lastPassed = true,
                    execCount = 3,
                ),
                onBack = {}, onSetCommandInput = {}, onExecuteCommand = {},
            )
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureSessionDebug() {
        rule.setContent { EthicalHackingTheme {
            SessionDebugScreenContent(
                connState = connected,
                sessState = SessionDebugState(
                    activeSessions = listOf("ssh: u0_a123@127.0.0.1:8022"),
                    isConnected = true,
                    uptimeMs = 754_000L,
                ),
                onBack = {}, onRefresh = {}, onDisconnect = {},
            )
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureVerificationDebug() {
        rule.setContent { EthicalHackingTheme {
            VerificationDebugScreenContent(
                connState = connected,
                verState = ConnectionVerificationEngine.VerificationState(
                    sshConnected = true,
                    testCommandsPassed = true,
                    whoamiOutput = "u0_a123",
                    ipAddress = "192.168.1.42",
                ),
                onBack = {},
                onRunVerification = { error("not called in capture") },
                onResetVerification = {},
            )
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureTermuxSetup() {
        rule.setContent { EthicalHackingTheme {
            TermuxSetupLessonContent(
                state = TermuxSetupState(),
                connState = GlobalConnectionState(),
                actions = TermuxSetupActions(),
                onBack = {}, onComplete = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
