package com.ethicalhacking.feature.notes

import androidx.compose.ui.test.junit4.createComposeRule
import com.ethicalhacking.core.capture.LayoutCapture
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme
import com.ethicalhacking.core.database.entity.NoteEntity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Captures the REAL Compose layout of All Notes (SCREEN.ALL_NOTES) and the per-lesson Notes editor (SCREEN.NOTES) for the portal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h2200dp-xxhdpi")
class NotesPortalCaptureTest {

    @get:Rule
    val rule = createComposeRule()

    private val sample = listOf(
        NoteEntity(1, "pentest", "lesson-nmap", "Remember: -sS is a SYN scan, -sT full connect."),
        NoteEntity(2, "crypto", "lesson-rsa", "RSA: public key encrypts, private key decrypts."),
    )

    @Test
    fun captureAllNotes() {
        rule.setContent { EthicalHackingTheme {
            AllNotesScreenContent(notes = sample, onBack = {})
        } }
        LayoutCapture.capture(rule)
    }

    @Test
    fun captureNotesEditor() {
        rule.setContent { EthicalHackingTheme {
            NotesScreenContent(
                lessonTitle = "Nmap Port Scanning",
                notes = sample.take(1),
                draft = "",
                isEditing = false,
                onBack = {}, onDraftChange = {}, onSave = {},
                onCancelEdit = {}, onEdit = {}, onDelete = {},
            )
        } }
        LayoutCapture.capture(rule)
    }
}
