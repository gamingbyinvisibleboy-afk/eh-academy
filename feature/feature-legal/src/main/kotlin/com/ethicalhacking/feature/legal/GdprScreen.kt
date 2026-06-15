package com.ethicalhacking.feature.legal

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.ui.components.DialogCard
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun GdprScreen(
    onBack: () -> Unit,
    vm: LegalViewModel = hiltViewModel(),
) {
    val state by vm.gdprState.collectAsState()
    GdprScreenContent(
        state = state,
        onBack = onBack,
        onExport = vm::exportData,
        onDeleteConfirmed = vm::requestDataDeletion,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.GDPR". The delete-confirm dialog is extracted below.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GdprScreenContent(
    state: GdprState,
    onBack: () -> Unit,
    onExport: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.stableId("SCREEN.GDPR"),
        topBar = {
            TopAppBar(
                title = { Text("Privacy Controls") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Your data rights", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Under GDPR/CCPA you have the right to access, export, and delete your personal data.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            RightCard(
                title = "Export my data",
                description = "Download a copy of your progress, XP history, and quiz results as JSON.",
                action = "Export",
                enabled = state !is GdprState.Loading,
                onClick = onExport
            )

            RightCard(
                modifier = Modifier.opensId("GDPR.DIALOG.DELETE_ACCOUNT"),
                title = "Delete my account",
                description = "Permanently delete all your data from our servers. This cannot be undone.",
                action = "Delete",
                enabled = state !is GdprState.Loading,
                destructive = true,
                onClick = { showDeleteConfirm = true }
            )

            when (val s = state) {
                is GdprState.Loading  -> LinearProgressIndicator(Modifier.fillMaxWidth())
                is GdprState.Deleted  -> SuccessBanner("Account deleted successfully.")
                is GdprState.Exported -> SuccessBanner("Export ready. Check your email.")
                is GdprState.Error    -> ErrorBanner(s.message ?: "Unknown error")
                is GdprState.Idle     -> Unit
            }
        }
    }

    if (showDeleteConfirm) {
        BasicAlertDialog(onDismissRequest = { showDeleteConfirm = false }) {
            DeleteAccountDialogContent(
                onConfirm = { showDeleteConfirm = false; onDeleteConfirmed() },
                onCancel = { showDeleteConfirm = false },
            )
        }
    }
}

/**
 * The delete-account dialog's card, extracted so portal capture can render it
 * outside the dialog window (PROJECT_MEMORY §8 recipe). Tagged
 * "GDPR.DIALOG.DELETE_ACCOUNT" — opens from "Delete my account" → Delete.
 */
@Composable
fun DeleteAccountDialogContent(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DialogCard(
        modifier = modifier.stableId("GDPR.DIALOG.DELETE_ACCOUNT"),
        containerColor = AlertDialogDefaults.containerColor,
        titleContentColor = AlertDialogDefaults.titleContentColor,
        textContentColor = AlertDialogDefaults.textContentColor,
        title = { Text("Delete account?") },
        text = { Text("All your progress, XP, badges, and purchase history will be permanently deleted. This cannot be undone.") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Delete permanently") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel") }
        },
    )
}

@Composable
private fun RightCard(
    title: String, description: String, action: String,
    enabled: Boolean, destructive: Boolean = false,
    modifier: Modifier = Modifier, onClick: () -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = onClick, enabled = enabled,
                colors = if (destructive) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ) else ButtonDefaults.buttonColors(),
                modifier = Modifier.align(Alignment.End)
            ) { Text(action) }
        }
    }
}

@Composable
private fun SuccessBanner(msg: String) =
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) { Text(msg, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onPrimaryContainer) }

@Composable
private fun ErrorBanner(msg: String) =
    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) { Text(msg, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer) }
