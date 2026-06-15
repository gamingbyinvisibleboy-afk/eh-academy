package com.ethicalhacking.feature.search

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
class SearchPortalCaptureTest {
    @get:Rule val rule = createComposeRule()
    @Test fun capture() {
        rule.setContent { EthicalHackingTheme {
            SearchScreenContent(query = "", results = emptyList(), onQueryChange = {}, onBack = {}, onNavigateToLesson = { _, _, _ -> })
        } }
        LayoutCapture.capture(rule)
    }
}
