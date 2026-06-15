package com.ethicalhacking.core.billing.ui

import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.ethicalhacking.core.ui.components.DialogCard
import com.ethicalhacking.core.ui.semantics.stableId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnlockDialog(
    courseTitle: String,
    priceDisplay: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        UnlockDialogContent(courseTitle, priceDisplay, onConfirm, onDismiss)
    }
}

/**
 * The unlock dialog's card, extracted so portal capture can render it outside
 * the dialog window (PROJECT_MEMORY §8 recipe). Tagged "COMPONENT.UNLOCK_DIALOG"
 * — the course-purchase prompt shown when unlocking a paid course.
 */
@Composable
fun UnlockDialogContent(
    courseTitle: String,
    priceDisplay: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DialogCard(
        modifier = modifier.stableId("COMPONENT.UNLOCK_DIALOG"),
        title = { Text("Unlock $courseTitle", fontWeight = FontWeight.Bold) },
        text = { Text("Get lifetime access to all topics, lessons, and quizzes for $priceDisplay.") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9F43)),
            ) {
                Text("Buy $priceDisplay", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        titleContentColor = Color.White,
        textContentColor = Color(0xFF8892B0),
    )
}
