package com.ethicalhacking.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.components.DialogCard
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onTermuxSetupClick: () -> Unit = {},
    onConnectionDebugClick: () -> Unit = {},
    onTerminalDebugClick: () -> Unit = {},
    onSessionDebugClick: () -> Unit = {},
    onVerificationDebugClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    vm: SettingsViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    SettingsScreenContent(
        state = state,
        onBack = onBack,
        onNavigateToProfile = onNavigateToProfile,
        onTermuxSetupClick = onTermuxSetupClick,
        onConnectionDebugClick = onConnectionDebugClick,
        onTerminalDebugClick = onTerminalDebugClick,
        onSessionDebugClick = onSessionDebugClick,
        onVerificationDebugClick = onVerificationDebugClick,
        onSetShowProgress = vm::setShowProgress,
        onSetAutoComplete = vm::setAutoComplete,
        onSetNotifications = vm::setNotifications,
        onSetDarkMode = vm::setDarkMode,
        onClearProgress = vm::clearAllProgress,
        modifier = modifier,
    )
}

/**
 * Stateless Settings UI — tagged with [stableId] "SCREEN.SETTINGS" so the portal
 * captures its REAL Compose layout. [SettingsScreen] wires it to the ViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenContent(
    state: SettingsState,
    onBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onTermuxSetupClick: () -> Unit,
    onConnectionDebugClick: () -> Unit,
    onTerminalDebugClick: () -> Unit,
    onSessionDebugClick: () -> Unit,
    onVerificationDebugClick: () -> Unit,
    onSetShowProgress: (Boolean) -> Unit,
    onSetAutoComplete: (Boolean) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onClearProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        BasicAlertDialog(onDismissRequest = { showClearDialog = false }) {
            ClearProgressDialogContent(
                onConfirm = { onClearProgress(); showClearDialog = false },
                onCancel = { showClearDialog = false },
            )
        }
    }

    Scaffold(
        modifier = modifier.stableId("SCREEN.SETTINGS"),
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold, color = accent) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
            item { SettingsSection("Learning") }
            item { ToggleRow("Show Progress on Home", Icons.Default.BarChart, state.showProgressOnHome, accent, onSetShowProgress) }
            item { ToggleRow("Auto-Mark Lesson Complete", Icons.Default.CheckCircle, state.autoMarkComplete, accent, onSetAutoComplete) }
            item { Spacer(Modifier.height(16.dp)); SettingsSection("Notifications") }
            item { ToggleRow("Daily Reminders", Icons.Default.Notifications, state.notificationsEnabled, accent, onSetNotifications) }
            item { Spacer(Modifier.height(16.dp)); SettingsSection("Display") }
            item { ToggleRow("Force Dark Mode", Icons.Default.DarkMode, state.darkModeForced, accent, onSetDarkMode) }
            item { Spacer(Modifier.height(16.dp)); SettingsSection("Lab Environment") }
            item {
                ActionRow("SSH Lab Setup (Termux)", Icons.Default.Terminal, Color(0xFF00FF88),
                    modifier = Modifier.opensId("SCREEN.TERMUX_SETUP")) { onTermuxSetupClick() }
            }
            item { Spacer(Modifier.height(8.dp)); SettingsSection("Debug Tools") }
            item {
                ActionRow("Connection Debug", Icons.Default.BugReport, Color(0xFF4A90D9),
                    modifier = Modifier.opensId("SCREEN.CONNECTION_DEBUG")) { onConnectionDebugClick() }
            }
            item {
                ActionRow("Terminal Debug", Icons.Default.Terminal, Color(0xFF00BCD4),
                    modifier = Modifier.opensId("SCREEN.TERMINAL_DEBUG")) { onTerminalDebugClick() }
            }
            item {
                ActionRow("Session Debug", Icons.Default.Link, Color(0xFFFF9800),
                    modifier = Modifier.opensId("SCREEN.SESSION_DEBUG")) { onSessionDebugClick() }
            }
            item {
                ActionRow("Verification Debug", Icons.Default.CheckCircle, Color(0xFF00E676),
                    modifier = Modifier.opensId("SCREEN.VERIFICATION_DEBUG")) { onVerificationDebugClick() }
            }
            item { Spacer(Modifier.height(16.dp)); SettingsSection("Account") }
            item {
                ActionRow("View Profile", Icons.Default.Person, accent,
                    modifier = Modifier.opensId("SCREEN.PROFILE")) { onNavigateToProfile() }
            }
            item { Spacer(Modifier.height(16.dp)); SettingsSection("Danger Zone") }
            item {
                ActionRow("Clear All Progress", Icons.Default.DeleteForever, Color(0xFFFF4444),
                    modifier = Modifier.opensId("SETTINGS.DIALOG.CLEAR_PROGRESS")) { showClearDialog = true }
            }
            item {
                Spacer(Modifier.height(32.dp))
                Text("EH Academy v1.0.0", color = Color(0xFF8892B0), style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.fillMaxWidth().wrapContentWidth())
            }
        }
    }
}

/**
 * The clear-progress dialog's card, extracted so portal capture can render it
 * outside the dialog window (PROJECT_MEMORY §8 recipe). Tagged
 * "SETTINGS.DIALOG.CLEAR_PROGRESS" — opens when tapping "Clear All Progress".
 */
@Composable
fun ClearProgressDialogContent(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DialogCard(
        modifier = modifier.stableId("SETTINGS.DIALOG.CLEAR_PROGRESS"),
        title = { Text("Clear Progress", fontWeight = FontWeight.Bold) },
        text = { Text("This will reset all course progress. This cannot be undone.") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4444)),
            ) {
                Text("Clear All", color = Color.White)
            }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}

@Composable
private fun SettingsSection(title: String) {
    Text(title, fontWeight = FontWeight.Bold, color = Color(0xFF8892B0), style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
private fun ToggleRow(label: String, icon: ImageVector, checked: Boolean, accent: Color, onToggle: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), color = Color.White)
        Switch(checked = checked, onCheckedChange = onToggle, colors = SwitchDefaults.colors(checkedThumbColor = accent, checkedTrackColor = accent.copy(alpha = 0.3f)))
    }
}

@Composable
private fun ActionRow(
    label: String, icon: ImageVector, color: Color,
    modifier: Modifier = Modifier, onClick: () -> Unit,
) {
    Row(
        modifier.fillMaxWidth().padding(vertical = 4.dp)
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
            .then(Modifier.clickable(onClick = onClick))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f), color = color, fontWeight = FontWeight.Medium)
        Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF8892B0))
    }
}
