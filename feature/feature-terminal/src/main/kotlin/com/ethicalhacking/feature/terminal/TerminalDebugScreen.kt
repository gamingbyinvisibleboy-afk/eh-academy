package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.ui.semantics.stableId

/**
 * Shows active SSH session state, last executed command + output, and allows
 * running arbitrary commands for live debugging of the terminal subsystem.
 */
@Composable
fun TerminalDebugScreen(
    onBack: () -> Unit,
    vm: DebugInfoViewModel = hiltViewModel(),
) {
    val connState by vm.connectionState.collectAsState()
    val termState by vm.termState.collectAsState()
    TerminalDebugScreenContent(
        connState = connState,
        termState = termState,
        onBack = onBack,
        onSetCommandInput = vm::setCommandInput,
        onExecuteCommand = vm::executeCommand,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.TERMINAL_DEBUG".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalDebugScreenContent(
    connState: GlobalConnectionState,
    termState: TerminalDebugState,
    onBack: () -> Unit,
    onSetCommandInput: (String) -> Unit,
    onExecuteCommand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)

    Scaffold(
        modifier = modifier.stableId("SCREEN.TERMINAL_DEBUG"),
        topBar = {
            TopAppBar(
                title = { Text("Terminal Debug", color = accent, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) }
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
            // ── Connection status ───────────────────────────────────────────
            DebugSectionCard("Active SSH Session", Color(0xFF4A90D9)) {
                val isConn = connState.status is ConnectionStatus.Connected
                DebugKV("Status",       connState.status.javaClass.simpleName, if (isConn) Color(0xFF00E676) else Color(0xFFFF6B6B))
                DebugKV("Host",         connState.host ?: "—")
                DebugKV("Port",         connState.port?.toString() ?: "—")
                DebugKV("Username",     connState.username ?: "—")
                DebugKV("Uptime",       connState.uptimeFormatted.ifEmpty { "0s" })
                DebugKV("Display addr", connState.displayAddress ?: "—")
            }

            // ── Last executed command ────────────────────────────────────────
            if (termState.lastCommand.isNotBlank()) {
                DebugSectionCard("Last Executed Command", Color(0xFFFF9800)) {
                    DebugKV("Command",   termState.lastCommand,
                        valueFont = FontFamily.Monospace)
                    DebugKV("Duration",  "${termState.lastDurationMs}ms")
                    DebugKV("Pass",      termState.lastPassed.toString(),
                        if (termState.lastPassed) Color(0xFF00E676) else Color(0xFFFF6B6B))
                    DebugKV("Exec #",    termState.execCount.toString())
                    Spacer(Modifier.height(4.dp))
                    Text("OUTPUT", color = Color(0xFF4A5568), fontSize = 9.sp, letterSpacing = 1.sp)
                    Text(
                        termState.lastOutput.take(3000).ifBlank { "(empty)" },
                        color = Color(0xFF64FFDA),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A0E1A), RoundedCornerShape(6.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(8.dp),
                    )
                }
            }

            // ── Command runner ───────────────────────────────────────────────
            DebugSectionCard("Command Runner", accent) {
                Text(
                    "Execute any command through active SSH session",
                    color = Color(0xFF8892B0), fontSize = 11.sp,
                )
                OutlinedTextField(
                    value = termState.commandInput,
                    onValueChange = onSetCommandInput,
                    placeholder = { Text("e.g. whoami", color = Color(0xFF4A5568), fontFamily = FontFamily.Monospace) },
                    singleLine = true,
                    enabled = !termState.isRunning,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onExecuteCommand() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Color(0xFF233554),
                        focusedTextColor = accent,
                        unfocusedTextColor = Color.White,
                        cursorColor = accent,
                    ),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        if (termState.isRunning) {
                            CircularProgressIndicator(color = accent, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(onClick = onExecuteCommand, enabled = termState.commandInput.isNotBlank()) {
                                Icon(Icons.Default.Send, null, tint = accent)
                            }
                        }
                    },
                )
                if (termState.errorMessage != null) {
                    Text(termState.errorMessage!!, color = Color(0xFFFF6B6B), fontSize = 11.sp)
                }
                if (!(connState.status is ConnectionStatus.Connected)) {
                    Text(
                        "⚠  Not connected — connect via the SSH icon in TopAppBar first",
                        color = Color(0xFFFF6B6B), fontSize = 11.sp,
                    )
                }
            }

            // ── Raw state ────────────────────────────────────────────────────
            DebugSectionCard("Raw Connection State") {
                Text(
                    buildString {
                        appendLine("ConnectionStatus: ${connState.status}")
                        appendLine("config.type:      ${connState.connectionType}")
                        appendLine("executions:       ${termState.execCount}")
                    },
                    color = Color(0xFF64FFDA),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF060A12), RoundedCornerShape(6.dp))
                        .horizontalScroll(rememberScrollState())
                        .padding(8.dp),
                )
            }
        }
    }
}

@Composable
internal fun DebugSectionCard(
    title: String,
    accentColor: Color = Color(0xFF4A90D9),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(10.dp))
            .border(1.dp, accentColor.copy(0.25f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title.uppercase(), color = accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        HorizontalDivider(color = accentColor.copy(0.15f))
        content()
    }
}

@Composable
internal fun DebugKV(
    key: String,
    value: String,
    valueColor: Color = Color(0xFFCDD6F4),
    valueFont: FontFamily = FontFamily.Default,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(key, color = Color(0xFF8892B0), fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontFamily = valueFont, fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.5f))
    }
}
