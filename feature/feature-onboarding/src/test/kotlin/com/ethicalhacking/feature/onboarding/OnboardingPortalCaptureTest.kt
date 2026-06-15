package com.ethicalhacking.feature.onboarding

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
 * Captures the REAL Compose layout of the Onboarding pager (SCREEN.ONBOARDING),
 * its goal-picker page (SCREEN.ONBOARDING.GOAL_PICKER), and the Placement test
 * in both states (SCREEN.PLACEMENT + SCREEN.PLACEMENT.STATE.RESULT) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class OnboardingPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureOnboarding() {
        rule.setContent { EthicalHackingTheme {
            OnboardingScreenContent(onFinished = {}, onGoalSelected = {})
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureGoalPicker() {
        rule.setContent { EthicalHackingTheme {
            GoalPickerContent(selected = DailyGoalOption.REGULAR, onGoalSelected = {})
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun capturePlacement() {
        rule.setContent { EthicalHackingTheme {
            PlacementScreenContent(
                state = PlacementState(selected = 0),
                onSelect = {}, onNext = {}, onComplete = {},
            )
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun capturePlacementResult() {
        rule.setContent { EthicalHackingTheme {
            PlacementScreenContent(
                state = PlacementState(current = 9, score = 8, finished = true),
                onSelect = {}, onNext = {}, onComplete = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
