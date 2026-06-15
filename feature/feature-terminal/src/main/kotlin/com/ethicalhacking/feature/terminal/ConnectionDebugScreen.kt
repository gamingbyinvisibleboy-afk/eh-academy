package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
 * Debug screen — visible only in debug builds (BuildConfig.DEBUG).
 * Shows the raw connection state, last error, and lets you trigger a test ping.
 * Accessible via Settings → Lab Environment → Debug Info.
 */
@Composable
fun ConnectionDebugScreen(
    onBack: () -> Unit,
    vm: GlobalConnectionViewModel = hiltViewModel(),
) {
    val connState by vm.connectionState.collectAsState()
    val form by vm.form.collectAsState()
    ConnectionDebugContent(connState, form, onBack, vm::disconnect, vm::connect, vm::fillTermux)
}

/** Stateless Connection Debug UI — tagged "SCREEN.CONNECTION_DEBUG" for capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionDebugContent(
    connState: GlobalConnectionState,
    form: ConnectionFormData,
    onBack: () -> Unit,
    onDisconnect: () -> Unit,
    onConnect: () -> Unit,
    onFillTermux: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)

    Scaffold(
        modifier = modifier.stableId("SCREEN.CONNECTION_DEBUG"),
        topBar = {
            TopAppBar(
                title = { Text("Connection Debug", color = accent, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = accent)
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
            DebugSection("Connection Status") {
                DebugRow("Status class",  connState.status.javaClass.simpleName)
                DebugRow("Is connected",  (connState.status is ConnectionStatus.Connected).toString())
                DebugRow("Display name",  connState.displayName)
                DebugRow("Host",          connState.host ?: "null")
                DebugRow("Port",          connState.port?.toString() ?: "null")
                DebugRow("Username",      connState.username ?: "null")
                DebugRow("Address",       connState.displayAddress ?: "null")
                DebugRow("Uptime",        connState.uptimeFormatted.ifEmpty { "0s" })
                DebugRow("Config type",   connState.connectionType?.name ?: "null")
            }

            if (connState.status is ConnectionStatus.Failed) {
                DebugSection("Last Error", errorColor = Color(0xFFFF6B6B)) {
                    val err = (connState.status as ConnectionStatus.Failed).error
                    Text(
                        text = err,
                        color = Color(0xFFFF6B6B),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFF1A0000), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                    )
                }
            }

            DebugSection("Form State") {
                DebugRow("Host field",    form.host)
                DebugRow("Port field",    form.port)
                DebugRow("Username",      form.username)
                DebugRow("Password set",  form.password.isNotBlank().toString())
                DebugRow("Is connecting", form.isConnecting.toString())
                DebugRow("Form valid",    form.isValid.toString())
                form.errorMessage?.let { DebugRow("Form error", it, valueColor = Color(0xFFFF6B6B)) }
            }

            DebugSection("Actions") {
                if (connState.status is ConnectionStatus.Connected) {
                    Button(
                        onClick = onDisconnect,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D1B1B)),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Disconnect", color = Color(0xFFFF6B6B)) }
                } else {
                    Button(
                        onClick = onConnect,
                        enabled = form.isValid && !form.isConnecting,
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Retry Connect", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold) }
                }
                OutlinedButton(
                    onClick = onFillTermux,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                ) { Text("Fill Termux Defaults") }
            }

            DebugSection("Raw State Dump") {
                MonoBlock(buildRawDump(connState))
            }
        }
    }
}

@Composable
private fun DebugSection(
    title: String,
    errorColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val accent = errorColor ?: Color(0xFF4A90D9)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(10.dp))
            .border(1.dp, accent.copy(0.3f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = title.uppercase(),
            color = accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
        )
        HorizontalDivider(color = accent.copy(0.2f))
        content()
    }
}

@Composable
private fun DebugRow(key: String, value: String, valueColor: Color = Color(0xFFCDD6F4)) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(key, color = Color(0xFF8892B0), fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(
            value,
            color = valueColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MonoBlock(text: String) {
    Text(
        text = text,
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

private fun buildRawDump(state: GlobalConnectionState): String = buildString {
    appendLine("GlobalConnectionState {")
    appendLine("  status      = ${state.status}")
    appendLine("  host        = ${state.host}")
    appendLine("  port        = ${state.port}")
    appendLine("  username    = ${state.username}")
    appendLine("  address     = ${state.displayAddress}")
    appendLine("  connType    = ${state.connectionType}")
    appendLine("  uptimeMs    = ${state.uptimeMs}")
    appendLine("  configId    = ${(state.config as? com.ethicalhacking.core.terminal.ConnectionConfig.Ssh)?.id}")
    appendLine("}")
}
