package com.ethicalhacking.feature.bookmarks

import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.core.database.entity.BookmarkEntity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the REAL Compose layout of the Bookmarks screen (SCREEN.BOOKMARKS) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class BookmarksPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val sample = listOf(
        BookmarkEntity(1, "pentest", "lesson-nmap", "Nmap Port Scanning", "Penetration Testing"),
        BookmarkEntity(2, "recon", "lesson-osint", "OSINT Fundamentals", "Reconnaissance"),
    )

    @Test
    fun captureBookmarks() {
        rule.setContent { EthicalHackingTheme {
            BookmarksScreenContent(
                bookmarks = sample,
                onBack = {}, onNavigateToLesson = { _, _ -> }, onRemoveBookmark = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
