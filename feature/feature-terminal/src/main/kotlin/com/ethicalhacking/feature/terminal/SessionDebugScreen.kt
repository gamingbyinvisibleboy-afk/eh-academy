package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.ui.semantics.stableId

/**
 * Shows active SSH session list, uptime, session persistence indicators,
 * and disconnect controls for debugging session lifecycle.
 */
@Composable
fun SessionDebugScreen(
    onBack: () -> Unit,
    vm: DebugInfoViewModel = hiltViewModel(),
) {
    val connState by vm.connectionState.collectAsState()
    val sessState by vm.sessState.collectAsState()
    LaunchedEffect(Unit) { vm.refreshSessions() }
    SessionDebugScreenContent(
        connState = connState,
        sessState = sessState,
        onBack = onBack,
        onRefresh = vm::refreshSessions,
        onDisconnect = vm::disconnect,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.SESSION_DEBUG".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDebugScreenContent(
    connState: GlobalConnectionState,
    sessState: SessionDebugState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)
    val isConnected = connState.status is ConnectionStatus.Connected

    Scaffold(
        modifier = modifier.stableId("SCREEN.SESSION_DEBUG"),
        topBar = {
            TopAppBar(
                title = { Text("Session Debug", color = accent, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, null, tint = accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Connection summary ──────────────────────────────────────────
            DebugSectionCard("Session Status", if (isConnected) Color(0xFF00E676) else Color(0xFFFF6B6B)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        Modifier
                            .size(12.dp)
                            .background(
                                if (isConnected) Color(0xFF00E676) else Color(0xFF8892B0),
                                CircleShape,
                            ),
                    )
                    Text(
                        if (isConnected) "Session Active" else "No Active Session",
                        color = if (isConnected) Color(0xFF00E676) else Color(0xFF8892B0),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
                DebugKV("Host",           connState.host ?: "—")
                DebugKV("Port",           connState.port?.toString() ?: "—")
                DebugKV("Username",       connState.username ?: "—")
                DebugKV("Config ID",      (connState.config as? com.ethicalhacking.core.terminal.ConnectionConfig.Ssh)?.id?.take(16)?.plus("…") ?: "—")
                DebugKV("Active config",  sessState.activeConfigId?.take(16)?.plus("…") ?: "none")
                DebugKV("Status class",   connState.status.javaClass.simpleName)
                DebugKV("Uptime",         connState.uptimeFormatted.ifEmpty { "0s" },
                    valueColor = if (isConnected) Color(0xFF00E676) else Color(0xFF8892B0))
            }

            // ── Session persistence test guide ──────────────────────────────
            DebugSectionCard("Persistence Test Guide", Color(0xFFFF9800)) {
                Text(
                    "To test session persistence:",
                    color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                )
                val steps = listOf(
                    "1. Connect SSH (green dot in TopAppBar)",
                    "2. Navigate to Debug Lab → Module 6",
                    "3. Run 'Create Persistence Marker' lesson",
                    "4. Navigate to any other screen and back",
                    "5. Run 'Verify Session Survived' lesson",
                    "6. Both marker.txt reads should pass ✓",
                )
                steps.forEach { step ->
                    Row(Modifier.padding(start = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("›", color = Color(0xFFFF9800), fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        Text(step, color = Color(0xFF8892B0), fontSize = 11.sp)
                    }
                }
            }

            // ── Active sessions list ──────────────────────────────────────
            DebugSectionCard("Active Session IDs", Color(0xFF4A90D9)) {
                if (sessState.activeSessions.isEmpty()) {
                    Text("No active sessions", color = Color(0xFF4A5568), fontSize = 12.sp)
                } else {
                    sessState.activeSessions.forEachIndexed { i, id ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0A0E1A), RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Session ${i + 1}", color = Color(0xFF8892B0), fontSize = 11.sp)
                            Text(id.take(24) + "…", color = Color(0xFF4A90D9), fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        }
                    }
                }
                OutlinedButton(
                    onClick = onRefresh,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4A90D9)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF233554)),
                ) { Text("Refresh Session List") }
            }

            // ── Controls ──────────────────────────────────────────────────
            DebugSectionCard("Session Controls", Color(0xFFFF6B6B)) {
                Button(
                    onClick = onDisconnect,
                    enabled = isConnected,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2D1B1B),
                        disabledContainerColor = Color(0xFF1A1A1A),
                    ),
                ) {
                    Text(
                        if (isConnected) "Disconnect Session" else "Not Connected",
                        color = if (isConnected) Color(0xFFFF6B6B) else Color(0xFF4A5568),
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    "After disconnect, reconnect using the SSH icon in the TopAppBar.",
                    color = Color(0xFF4A5568), fontSize = 10.sp,
                )
            }

            // ── Raw connection state dump ────────────────────────────────
            DebugSectionCard("Raw State") {
                Text(
                    buildString {
                        appendLine("status:     ${connState.status}")
                        appendLine("host:       ${connState.host}")
                        appendLine("port:       ${connState.port}")
                        appendLine("username:   ${connState.username}")
                        appendLine("uptimeMs:   ${connState.uptimeMs}")
                        appendLine("sessions:   ${sessState.activeSessions.size}")
                        appendLine("activeId:   ${sessState.activeConfigId?.take(20)}")
                    },
                    color = Color(0xFF64FFDA),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF060A12), RoundedCornerShape(6.dp))
                        .padding(8.dp),
                )
            }
        }
    }
}
