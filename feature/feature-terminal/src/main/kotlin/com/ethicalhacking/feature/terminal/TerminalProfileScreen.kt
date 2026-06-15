package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.ui.components.DialogCard
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun TerminalProfileScreen(
    onBack: () -> Unit,
    onAddProfile: () -> Unit,
    onEditProfile: (String) -> Unit,
    vm: TerminalProfileViewModel = hiltViewModel(),
) {
    val profiles by vm.profiles.collectAsState()
    val activeId by vm.activeConfigId.collectAsState()
    TerminalProfileScreenContent(
        profiles = profiles,
        activeId = activeId,
        onBack = onBack,
        onAddProfile = onAddProfile,
        onEditProfile = onEditProfile,
        onActivate = vm::activateProfile,
        onDelete = vm::deleteProfile,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.TERMINAL_PROFILE".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalProfileScreenContent(
    profiles: List<ConnectionConfig>,
    activeId: String?,
    onBack: () -> Unit,
    onAddProfile: () -> Unit,
    onEditProfile: (String) -> Unit,
    onActivate: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)

    Scaffold(
        modifier = modifier.stableId("SCREEN.TERMINAL_PROFILE"),
        topBar = {
            TopAppBar(
                title = { Text("SSH Profiles", color = accent, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = accent)
                    }
                },
                actions = {
                    IconButton(onClick = onAddProfile) {
                        Icon(Icons.Default.Add, "Add profile", tint = accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddProfile,
                containerColor = accent,
                contentColor = Color(0xFF0A0E1A),
            ) {
                Icon(Icons.Default.Add, "Add connection")
            }
        },
    ) { padding ->
        if (profiles.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Lock,
                        null,
                        tint = Color(0xFF2D3748),
                        modifier = Modifier.size(64.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("No connections configured", color = Color(0xFF8892B0))
                    Spacer(Modifier.height(4.dp))
                    Text("Tap + to add an SSH connection", color = Color(0xFF4A5568), fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
            ) {
                items(profiles, key = { (it as? ConnectionConfig.Ssh)?.id ?: it.hashCode().toString() }) { config ->
                    ProfileCard(
                        config = config,
                        isActive = (config as? ConnectionConfig.Ssh)?.id == activeId,
                        accentColor = accent,
                        onActivate = { (config as? ConnectionConfig.Ssh)?.id?.let { id -> onActivate(id) } },
                        onEdit = { (config as? ConnectionConfig.Ssh)?.id?.let { id -> onEditProfile(id) } },
                        onDelete = { (config as? ConnectionConfig.Ssh)?.id?.let { id -> onDelete(id) } },
                    )
                }
            }
        }
    }
}

/**
 * The delete-profile dialog's card, extracted so portal capture can render it
 * outside the dialog window (PROJECT_MEMORY §8 recipe). Tagged
 * "TERMINAL_PROFILE.DIALOG.DELETE" — opens from a profile card's delete action.
 */
@Composable
fun DeleteProfileDialogContent(
    profileName: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DialogCard(
        modifier = modifier.stableId("TERMINAL_PROFILE.DIALOG.DELETE"),
        title = { Text("Delete profile?") },
        text = { Text("This will disconnect and remove \"$profileName\".") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = Color(0xFFFF6B6B))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileCard(
    config: ConnectionConfig,
    isActive: Boolean,
    accentColor: Color,
    onActivate: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val ssh = config as? ConnectionConfig.Ssh
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        BasicAlertDialog(onDismissRequest = { showDeleteDialog = false }) {
            DeleteProfileDialogContent(
                profileName = ssh?.name ?: "profile",
                onConfirm = { showDeleteDialog = false; onDelete() },
                onCancel = { showDeleteDialog = false },
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isActive) Color(0xFF0D2137) else Color(0xFF111827),
                RoundedCornerShape(12.dp),
            )
            .border(
                1.dp,
                if (isActive) accentColor.copy(0.5f) else Color(0xFF1E2A3A),
                RoundedCornerShape(12.dp),
            )
            .clickable { onActivate() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Status dot
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(if (isActive) accentColor else Color(0xFF2D3748), CircleShape),
        )

        Column(Modifier.weight(1f)) {
            Text(
                text = ssh?.name ?: "Unknown",
                color = if (isActive) accentColor else Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
            Text(
                text = "${ssh?.username ?: "?"}@${ssh?.displayHost ?: "?"}",
                color = Color(0xFF8892B0),
                fontSize = 12.sp,
            )
            if (ssh?.isTermux == true) {
                Text("Termux (localhost)", color = Color(0xFF64FFDA), fontSize = 10.sp)
            }
        }

        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.Edit, "Edit", tint = Color(0xFF4A5568))
        }
        IconButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.size(32.dp).opensId("TERMINAL_PROFILE.DIALOG.DELETE"),
        ) {
            Icon(Icons.Default.Delete, "Delete", tint = Color(0xFF4A5568))
        }
    }
}
