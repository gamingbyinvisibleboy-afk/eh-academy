package com.ethicalhacking.feature.certificates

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
 * Captures the REAL Compose layout of the Certificate screen (SCREEN.CERTIFICATE) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class CertificatePortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun captureCertificate() {
        rule.setContent { EthicalHackingTheme {
            CertificateScreenContent(
                cert = CertificateData(
                    courseTitle = "Penetration Testing",
                    courseId = "pentest",
                    userName = "Ethical Hacker",
                    completionDate = "June 13, 2026",
                    totalLessons = 35,
                    totalHours = 14,
                ),
                onBack = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
