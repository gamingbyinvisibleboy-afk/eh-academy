package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.terminal.SshAuthMethod
import com.ethicalhacking.core.ui.semantics.stableId
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the SSH connection sheet (what opens when you tap the SSH chip) in
 * BOTH states, plus the chip's connected state — so the portal walks the real
 * flow: chip → sheet → connected variant, never stopping at the chip icon.
 *
 *   HOME.TOPBAR.SSH_STATUS.SHEET                  — default (disconnected) sheet
 *   HOME.TOPBAR.SSH_STATUS.SHEET.STATE.CONNECTED  — connected variant
 *   HOME.TOPBAR.SSH_STATUS.STATE.CONNECTED        — the chip while connected
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class ConnectionSheetPortalCaptureTest {
    @get:Rule val rule = createComposeRule()

    private val sampleProfile = ConnectionConfig.Ssh(
        id = "sample",
        name = "Termux (this phone)",
        host = "127.0.0.1",
        port = 8022,
        username = "u0_a123",
        authMethod = SshAuthMethod.Password("password"),
    )

    private val connectedState = GlobalConnectionState(
        status = ConnectionStatus.Connected(host = "127.0.0.1", username = "u0_a123"),
        config = sampleProfile,
        uptimeMs = 754_000L, // 12m 34s
    )

    @Test fun captureSheetDisconnected() {
        rule.setContent { EthicalHackingTheme {
            // same backdrop the ModalBottomSheet gives it in the real APK
            Box(Modifier.background(Color(0xFF111827))) {
            ConnectionSheetContent(
                connectionState = GlobalConnectionState(),
                form = ConnectionFormData(),
                savedProfiles = listOf(sampleProfile),
                onDismiss = {}, onConnect = {}, onDisconnect = {},
                onSetName = {}, onSetHost = {}, onSetPort = {},
                onSetUsername = {}, onSetPassword = {},
                onLoadProfile = {}, onFillTermux = {},
            )
            }
        } }
        LayoutCapture.capture(rule)
    }

    @Test fun captureSheetConnected() {
        rule.setContent { EthicalHackingTheme {
            Box(Modifier.background(Color(0xFF111827))) {
            ConnectionSheetContent(
                connectionState = connectedState,
                form = ConnectionFormData(),
                savedProfiles = listOf(sampleProfile),
                onDismiss = {}, onConnect = {}, onDisconnect = {},
                onSetName = {}, onSetHost = {}, onSetPort = {},
                onSetUsername = {}, onSetPassword = {},
                onLoadProfile = {}, onFillTermux = {},
                captureId = "HOME.TOPBAR.SSH_STATUS.SHEET.STATE.CONNECTED",
            )
            }
        } }
        LayoutCapture.capture(rule)
    }

    @Test fun captureChipConnected() {
        rule.setContent { EthicalHackingTheme {
            ConnectionStatusChip(
                state = connectedState,
                onClick = {},
                modifier = Modifier.stableId("HOME.TOPBAR.SSH_STATUS.STATE.CONNECTED"),
            )
        } }
        LayoutCapture.capture(rule)
    }
}
