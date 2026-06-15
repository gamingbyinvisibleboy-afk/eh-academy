package com.ethicalhacking.feature.terminal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.ui.semantics.stableId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionBottomSheet(
    connectionState: GlobalConnectionState,
    form: ConnectionFormData,
    savedProfiles: List<ConnectionConfig>,
    onDismiss: () -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onSetName: (String) -> Unit,
    onSetHost: (String) -> Unit,
    onSetPort: (String) -> Unit,
    onSetUsername: (String) -> Unit,
    onSetPassword: (String) -> Unit,
    onLoadProfile: (ConnectionConfig) -> Unit,
    onFillTermux: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF111827),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color(0xFF233554), RoundedCornerShape(2.dp)),
            )
        },
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        ConnectionSheetContent(
            connectionState, form, savedProfiles,
            onDismiss, onConnect, onDisconnect,
            onSetName, onSetHost, onSetPort, onSetUsername, onSetPassword,
            onLoadProfile, onFillTermux,
        )
    }
}

/**
 * The bottom-sheet's content, extracted so it can be rendered and captured
 * outside the ModalBottomSheet overlay (see PROJECT_MEMORY §8 recipe). Tagged
 * "HOME.TOPBAR.SSH_STATUS.SHEET" — this is what opens when you tap the SSH
 * status chip. [captureId] lets capture tests render STATE variants (e.g.
 * "….SHEET.STATE.CONNECTED") without colliding with the default capture.
 */
@Composable
fun ConnectionSheetContent(
    connectionState: GlobalConnectionState,
    form: ConnectionFormData,
    savedProfiles: List<ConnectionConfig>,
    onDismiss: () -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onSetName: (String) -> Unit,
    onSetHost: (String) -> Unit,
    onSetPort: (String) -> Unit,
    onSetUsername: (String) -> Unit,
    onSetPassword: (String) -> Unit,
    onLoadProfile: (ConnectionConfig) -> Unit,
    onFillTermux: () -> Unit,
    modifier: Modifier = Modifier,
    captureId: String = "HOME.TOPBAR.SSH_STATUS.SHEET",
) {
    val accent = Color(0xFF00FF88)
    val isConnected = connectionState.status is ConnectionStatus.Connected
    val isConnecting = connectionState.status is ConnectionStatus.Connecting || form.isConnecting

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 40.dp)
            .stableId(captureId),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
            // Header
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("SSH Connection", color = accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Connect to Termux or any SSH server", color = Color(0xFF8892B0), fontSize = 12.sp)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, null, tint = Color(0xFF4A5568))
                }
            }

            // Live status card
            LiveStatusCard(connectionState, accent)

            // Uptime
            AnimatedVisibility(isConnected && connectionState.uptimeFormatted.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D2137), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Uptime", color = Color(0xFF8892B0), fontSize = 13.sp)
                    Text(connectionState.uptimeFormatted, color = accent, fontFamily = FontFamily.Monospace, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Disconnect button when connected
            if (isConnected) {
                Button(
                    onClick = onDisconnect,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D1B1B)),
                ) {
                    Text("Disconnect", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                }
                return@Column
            }

            // Quick presets
            Text("Quick Presets", color = Color(0xFF8892B0), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PresetButton("Termux\n127.0.0.1:8022", accent, onClick = onFillTermux, modifier = Modifier.weight(1f))
                PresetButton("SSH\nPort 22", Color(0xFF4A90D9), onClick = { onSetPort("22") }, modifier = Modifier.weight(1f))
            }

            // Saved profiles
            if (savedProfiles.isNotEmpty()) {
                Text("Saved Profiles", color = Color(0xFF8892B0), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                savedProfiles.forEach { profile ->
                    val ssh = profile as? ConnectionConfig.Ssh ?: return@forEach
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0D1B2E), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF1E2A3A), RoundedCornerShape(8.dp))
                            .clickable { onLoadProfile(profile) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(Modifier.size(8.dp).background(accent.copy(0.4f), CircleShape))
                        Column(Modifier.weight(1f)) {
                            Text(ssh.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("${ssh.username}@${ssh.host}:${ssh.port}", color = Color(0xFF8892B0), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                        Text("Load", color = accent, fontSize = 11.sp)
                    }
                }
            }

            // Connection type indicator (SSH only for now)
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0D2137), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(8.dp).background(accent, CircleShape))
                Text("SSH / Termux", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("More types coming soon", color = Color(0xFF4A5568), fontSize = 10.sp)
            }

            // Form fields
            ConnField("Profile Name", form.name, onSetName, "My Lab Server")
            ConnField("Host / IP Address", form.host, onSetHost, "192.168.1.100 or 127.0.0.1")
            ConnField("Port", form.port, onSetPort, "22", keyboard = KeyboardType.Number)
            ConnField("Username", form.username, onSetUsername, "root")
            ConnField("Password", form.password, onSetPassword, "SSH password", isPassword = true)

            // Error
            form.errorMessage?.let { msg ->
                Text(msg, color = Color(0xFFFF6B6B), fontSize = 12.sp)
            }

            // Connect button
            Button(
                onClick = onConnect,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = form.isValid && !isConnecting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    disabledContainerColor = Color(0xFF1A2A1A),
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                if (isConnecting) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color(0xFF0A0E1A), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Connecting…", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold)
                } else {
                    Text("Connect", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
}

@Composable
private fun LiveStatusCard(state: GlobalConnectionState, accent: Color) {
    val color = statusColor(state.status)
    val (label, subLabel) = when (val s = state.status) {
        is ConnectionStatus.Connected    -> "Connected" to "${s.username}@${state.displayAddress}"
        is ConnectionStatus.Connecting   -> "Connecting…" to (state.displayAddress ?: "")
        is ConnectionStatus.Reconnecting -> "Reconnecting…" to (state.displayAddress ?: "")
        is ConnectionStatus.Failed       -> "Connection Failed" to s.error
        is ConnectionStatus.Disconnected -> "Not Connected" to "Tap Connect to start"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color.copy(0.06f), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(0.3f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ConnectionIndicator(status = state.status, size = 12.dp)
        Column {
            Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            if (subLabel.isNotEmpty()) {
                Text(subLabel, color = color.copy(0.7f), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
            if (state.status is ConnectionStatus.Connected) {
                Text(state.displayName, color = color.copy(0.5f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ConnField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    isPassword: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text,
) {
    val accent = Color(0xFF00FF88)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Color(0xFF8892B0), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Color(0xFF2D3748), fontSize = 13.sp) },
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color.White,
                fontFamily = if (label.contains("Password") || label.contains("Host") || label.contains("Port")) FontFamily.Monospace else androidx.compose.ui.text.font.FontFamily.Default,
                fontSize = 13.sp,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = Color(0xFF1E2A3A),
                cursorColor = accent,
                focusedContainerColor = Color(0xFF0D1B2E),
                unfocusedContainerColor = Color(0xFF0D1B2E),
            ),
            shape = RoundedCornerShape(8.dp),
        )
    }
}

@Composable
private fun PresetButton(label: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(color.copy(0.08f), RoundedCornerShape(10.dp))
            .border(1.dp, color.copy(0.3f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 15.sp)
    }
}
