package com.ethicalhacking.feature.shop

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
 * Captures the REAL Compose layout of the XP Shop (SCREEN.SHOP) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class ShopPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureShop() {
        rule.setContent { EthicalHackingTheme {
            ShopScreenContent(state = ShopState(totalXp = 1250), onBack = {}, onBuy = {})
        } }
        LayoutCapture.capture(rule)
    }
}
