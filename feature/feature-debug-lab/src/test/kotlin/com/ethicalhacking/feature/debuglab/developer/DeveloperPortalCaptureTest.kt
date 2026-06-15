package com.ethicalhacking.feature.debuglab.developer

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
class DeveloperPortalCaptureTest {
    @get:Rule val rule = createComposeRule()

    @Test fun developerTools() {
        rule.setContent { EthicalHackingTheme {
            DeveloperToolsScreen(onBack = {}, onOpenTree = {}, onOpenSearch = {})
        } }
        LayoutCapture.capture(rule)
    }

    @Test fun platformSearch() {
        rule.setContent { EthicalHackingTheme { PlatformSearchScreen(onBack = {}) } }
        LayoutCapture.capture(rule)
    }

    @Test fun platformTree() {
        rule.setContent { EthicalHackingTheme { PlatformTreeScreen(onBack = {}) } }
        LayoutCapture.capture(rule)
    }

    @Test fun captureInspectorSheet() {
        val sampleEntry = com.ethicalhacking.core.registry.PlatformEntry(
            id = "HOME.TOPBAR.SSH_STATUS",
            displayName = "SSH Status Chip",
            type = com.ethicalhacking.core.registry.EntryType.UI_COMPONENT,
            parentId = "HOME.TOPBAR",
            description = "ConnectionStatusChip showing live SSH connection state.",
            tags = listOf("ssh", "chip", "status"),
            metadata = mapOf("screen" to "SCREEN.HOME", "componentType" to "COMPONENT"),
            sourceFile = "feature/feature-terminal/ConnectionStatusChip.kt",
        )
        rule.setContent { EthicalHackingTheme {
            InspectorPanelContent(entry = sampleEntry, copied = false, onCopy = {}, onDismiss = {})
        } }
        LayoutCapture.capture(rule)
    }
}
